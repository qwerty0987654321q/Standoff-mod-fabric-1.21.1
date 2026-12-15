package dev.standoff;

import net.fabricmc.api.ModInitializer;

public class StandoffMod implements ModInitializer {
    public static final String MOD_ID = "standoff";

    @Override
    public void onInitialize() {
        ModItems.register();
    }
}
