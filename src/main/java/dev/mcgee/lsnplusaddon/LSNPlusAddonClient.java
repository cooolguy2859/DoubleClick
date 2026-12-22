package dev.mcgee.lsnplusaddon;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class LSNPlusAddonClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(ResourceLocation.fromNamespaceAndPath("lsnplusaddon", "controls"));

    private static KeyMapping runVisualTestKey;
    private static KeyMapping openSettingsKey;

    // -1 means idle. A value of 2 produces the follow-up visual exactly
    // two END_CLIENT_TICK events after the initial pulse.
    private int ticksUntilSecondPulse = -1;
    private int testSequence = 0;

    @Override
    public void onInitializeClient() {
        LSNPlusConfig.load();

        runVisualTestKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.lsnplusaddon.run_visual_test",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F8,
                CATEGORY
        ));

        openSettingsKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.lsnplusaddon.open_settings",
                InputConstants.Type.KEYBOARD,
                InputConstants.KEY_F9,
                CATEGORY
        ));

        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(Minecraft client) {
        // Advance an already-running sequence before processing new key
        // presses, so a newly started sequence gets two complete ticks.
        if (ticksUntilSecondPulse > 0) {
            ticksUntilSecondPulse--;
            if (ticksUntilSecondPulse == 0) {
                showPulse(client, 2);
                ticksUntilSecondPulse = -1;
            }
        }

        while (runVisualTestKey.consumeClick()) {
            startVisualTest(client);
        }

        while (openSettingsKey.consumeClick()) {
            client.setScreen(new LSNPlusSettingsScreen(client.screen));
        }
    }

    private void startVisualTest(Minecraft client) {
        if (client.player == null) {
            return;
        }

        testSequence++;
        showPulse(client, 1);
        ticksUntilSecondPulse = 2;

        if (LSNPlusConfig.get().debugMessages) {
            client.player.displayClientMessage(
                    Component.literal("[LSN+] Visual test #" + testSequence + " queued (2 ticks)"),
                    false
            );
        }
    }

    private void showPulse(Minecraft client, int pulseNumber) {
        if (client.player == null) {
            return;
        }

        if (LSNPlusConfig.get().actionBarFeedback) {
            client.player.displayClientMessage(
                    Component.literal("LSN+ Addon  •  Visual pulse " + pulseNumber),
                    true
            );
        }

        if (LSNPlusConfig.get().debugMessages) {
            LSNPlusConfig.LOGGER.info("Visual test #{} pulse {}", testSequence, pulseNumber);
        }
    }
}
