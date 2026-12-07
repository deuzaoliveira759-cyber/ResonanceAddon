package resonanceaddon.content;

import arc.graphics.Color;
import mindustry.content.Items;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import resonanceaddon.world.blocks.resonance.ResonanceBlock;

public class ModBlocks {
    public static Block resonanceNode, resonanceGenerator;

    public static void load() {
        resonanceNode = new ResonanceBlock("resonance-node") {{
            requirements(Category.power, ItemStack.with(Items.copper, 25, Items.silicon, 15));
            size = 2;
            health = 240;
            resonanceCapacity = 150f;
            resonanceGeneration = 0f;
            range = 96f; // 12 tiles
            transferRate = 1.2f;
            resonanceColor = Color.valueOf("b57edc");
        }};

        resonanceGenerator = new ResonanceBlock("resonance-generator") {{
            requirements(Category.power, ItemStack.with(Items.titanium, 40, Items.silicon, 30, Items.thorium, 20));
            size = 3;
            health = 480;
            resonanceCapacity = 300f;
            resonanceGeneration = 0.25f; // 15 resonance/sec
            range = 120f; // 15 tiles
            transferRate = 2.0f;
            resonanceColor = Color.valueOf("7df9ff");
        }};
    }
}
