package resonanceaddon;

import mindustry.mod.Mod;
import resonanceaddon.content.ModBlocks;

public class YourMod extends Mod {
    @Override
    public void loadContent() {
        ModBlocks.load();
    }
}
