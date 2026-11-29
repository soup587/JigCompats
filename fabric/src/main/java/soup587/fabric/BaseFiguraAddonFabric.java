package soup587.fabric;

import net.fabricmc.api.ModInitializer;

import soup587.jigcompats.JigCompats;

public final class BaseFiguraAddonFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        // This code runs as soon as Minecraft is in a mod-load-ready state.
        // However, some things (like resources) may still be uninitialized.
        // Proceed with mild caution.

        // Run our common setup.
        JigCompats.init();
    }
}
