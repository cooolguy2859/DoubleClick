package dev.mcgee.doubleclick;

import net.fabricmc.api.ClientModInitializer;

/**
 * DoubleClick is driven by the MinecraftClient mixin.
 * No keybind or toggle is registered.
 */
public final class DoubleClickClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // The client mixin handles the automatic two-tick follow-up.
    }
}
