package dev.mcgee.doubleclick;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.particle.ParticleTypes;

/**
 * Automatic visual timing demo.
 *
 * It emits a first cosmetic particle ring, then a second ring two client
 * ticks later. The sequence restarts immediately after the second ring.
 * It does not inspect targets, read attack input, use items, send packets,
 * or call any attack or damage method.
 */
public final class DoubleClickClient implements ClientModInitializer {
    private int sequenceTick;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            sequenceTick = 0;
            return;
        }

        if (sequenceTick == 0) {
            showPulse(client, 1);
        } else if (sequenceTick == 2) {
            showPulse(client, 2);
        }

        // 0 -> 1 -> 2 -> 0: no cooldown between visual sequences.
        sequenceTick = (sequenceTick + 1) % 3;
    }

    private void showPulse(MinecraftClient client, int pulseNumber) {
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        if (world == null || player == null) {
            return;
        }

        int particleCount = pulseNumber == 1 ? 8 : 12;
        double radius = pulseNumber == 1 ? 0.55 : 0.95;
        double y = player.getY() + 1.0;

        for (int i = 0; i < particleCount; i++) {
            double angle = (Math.PI * 2.0 * i) / particleCount;
            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;

            world.addParticle(
                    ParticleTypes.END_ROD,
                    false,
                    true,
                    x,
                    y,
                    z,
                    Math.cos(angle) * 0.008,
                    0.015,
                    Math.sin(angle) * 0.008
            );
        }
    }
}
