package dev.mcgee.doubleclick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;

/**
 * Non-combat timing demonstration.
 *
 * When a world is entered, shows a first action-bar pulse and a second
 * pulse two client ticks later. It does not read attack input, inspect
 * entities, use items, send packets, or cause damage.
 */
public final class DoubleClickClient implements ClientModInitializer {
    private int ticksAfterJoin = -1;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            ticksAfterJoin = -1;
            return;
        }

        if (ticksAfterJoin == -1) {
            ticksAfterJoin = 0;
            client.player.sendMessage(Text.literal("DoubleClick visual test: pulse 1"), true);
            return;
        }

        ticksAfterJoin++;
        if (ticksAfterJoin == 2) {
            client.player.sendMessage(Text.literal("DoubleClick visual test: pulse 2"), true);
            ticksAfterJoin = -2;
        }
    }
}
