package resonanceaddon.world.blocks.resonance;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.ui.Bar;
import mindustry.world.Block;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;

import static mindustry.Vars.world;

public class ResonanceBlock extends Block {
    /** Maximum resonance energy this block can store. */
    public float resonanceCapacity = 100f;
    /** Resonance generated per tick (60 ticks = 1 second). */
    public float resonanceGeneration = 0f;
    /** Maximum tile range to link and transfer resonance to nearby ResonanceBuilds. */
    public float range = 80f;
    /** Transfer speed per tick between linked blocks. */
    public float transferRate = 0.5f;
    /** Visual pulse color for resonance links and aura. */
    public Color resonanceColor = Color.valueOf("a865ff");

    public ResonanceBlock(String name) {
        super(name);
        update = true;
        solid = true;
        sync = true;
        group = BlockGroup.power;
    }

    @Override
    public void setStats() {
        super.setStats();
        stats.add(Stat.range, range / 8f, StatUnit.blocks);
        stats.add(Stat.powerCapacity, resonanceCapacity, StatUnit.none);
        if (resonanceGeneration > 0f) {
            stats.add(Stat.basePowerGeneration, resonanceGeneration * 60f, StatUnit.perSecond);
        }
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("resonance", (ResonanceBuild entity) -> new Bar(
            () -> "Resonance: " + Mathf.round(entity.resonance) + " / " + Mathf.round(resonanceCapacity),
            () -> resonanceColor,
            () -> entity.resonanceFraction()
        ));
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * 8f + offset, y * 8f + offset, range, resonanceColor);
    }

    public class ResonanceBuild extends Building {
        public float resonance = 0f;
        protected final Seq<ResonanceBuild> linked = new Seq<>();

        public float resonanceFraction() {
            return resonanceCapacity <= 0f ? 0f : Mathf.clamp(resonance / resonanceCapacity);
        }

        @Override
        public void updateTile() {
            // Generate resonance if configured as a source
            if (resonanceGeneration > 0f) {
                resonance = Mathf.clamp(resonance + resonanceGeneration * edelta(), 0f, resonanceCapacity);
            }

            // Scan for nearby ResonanceBuilds every 30 ticks
            if (timer(0, 30f)) {
                linked.clear();
                world. buildupIterate(x, y, range, other -> {
                    if (other != this && other.team == team && other instanceof ResonanceBuild rb) {
                        if (within(rb, range)) {
                            linked.add(rb);
                        }
                    }
                });
            }

            // Equalize resonance across linked neighbors
            for (ResonanceBuild other : linked) {
                if (other.isValid() && resonance > other.resonance) {
                    float diff = (resonance - other.resonance) * 0.5f;
                    float transfer = Math.min(diff, transferRate * edelta());
                    float space = other.block instanceof ResonanceBlock rb ? rb.resonanceCapacity - other.resonance : 0f;
                    float actual = Math.min(transfer, space);

                    if (actual > 0.001f) {
                        resonance -= actual;
                        other.resonance += actual;
                    }
                }
            }
        }

        @Override
        public void draw() {
            super.draw();

            // Draw glowing core proportional to stored resonance
            if (resonance > 0.1f) {
                Draw.color(resonanceColor);
                Draw.alpha(resonanceFraction() * 0.75f);
                Lines.stroke(1.5f);
                Lines.circle(x, y, (size * 4f) + Mathf.absin(Time.time, 6f, 2f));
                Draw.reset();
            }

            // Draw resonance beams to linked blocks with lower charge
            for (ResonanceBuild other : linked) {
                if (other.isValid() && resonance > other.resonance + 1f) {
                    Draw.color(resonanceColor, Pal.accent, Mathf.absin(Time.time, 8f, 1f));
                    Draw.alpha(0.6f);
                    Lines.stroke(1.2f);
                    Lines.line(x, y, other.x, other.y);
                    Draw.reset();
                }
            }
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            Drawf.dashCircle(x, y, range, resonanceColor);
        }

        @Override
        public void write(Writes write) {
            super.write(write);
            write.f(resonance);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            resonance = read.f();
        }
    }
}
