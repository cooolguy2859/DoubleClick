package dev.mcgee.doubleclick.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;
    @Shadow @Nullable public ClientWorld world;
    @Shadow @Nullable public Screen currentScreen;
    @Shadow @Nullable public HitResult crosshairTarget;

    @Unique
    private final List<DoubleClick$QueuedAttack> doubleclick$queuedAttacks = new ArrayList<>();

    @Unique
    private boolean doubleclick$executingQueuedAttack;

    /**
     * Detect the player's normal attack input. If the player is holding an
     * axe and the aimed-at living entity is actively blocking with a shield,
     * queue exactly one follow-up for two subsequent client ticks later.
     */
    @Inject(method = "doAttack", at = @At("HEAD"))
    private void doubleclick$queueFollowUp(CallbackInfoReturnable<Boolean> cir) {
        if (doubleclick$executingQueuedAttack || player == null || currentScreen != null) {
            return;
        }

        if (!(player.getMainHandStack().getItem() instanceof AxeItem)) {
            return;
        }

        if (!(crosshairTarget instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = entityHit.getEntity();
        if (!(target instanceof LivingEntity livingTarget) || !livingTarget.isAlive()) {
            return;
        }

        if (livingTarget.isBlocking()
                && livingTarget.getActiveItem().isOf(Items.SHIELD)) {
            doubleclick$queuedAttacks.add(new DoubleClick$QueuedAttack(target.getId(), 2));
        }
    }

    /**
     * Count down at the start of each client tick. Since doAttack is normally
     * processed later in the same tick, a value of 2 expires after the next
     * two complete client ticks.
     */
    @Inject(method = "tick", at = @At("HEAD"))
    private void doubleclick$processQueuedAttacks(CallbackInfo ci) {
        if (player == null || world == null || currentScreen != null) {
            doubleclick$queuedAttacks.clear();
            return;
        }

        if (doubleclick$queuedAttacks.isEmpty()) {
            return;
        }

        Iterator<DoubleClick$QueuedAttack> iterator = doubleclick$queuedAttacks.iterator();
        while (iterator.hasNext()) {
            DoubleClick$QueuedAttack queued = iterator.next();
            queued.ticksRemaining--;

            if (queued.ticksRemaining > 0) {
                continue;
            }

            iterator.remove();
            doubleclick$performFollowUp(queued.targetEntityId);
        }
    }

    @Unique
    private void doubleclick$performFollowUp(int targetEntityId) {
        if (player == null || world == null || currentScreen != null
                || !(player.getMainHandStack().getItem() instanceof AxeItem)
                || !(crosshairTarget instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = world.getEntityById(targetEntityId);
        if (!(target instanceof LivingEntity) || !target.isAlive()
                || entityHit.getEntity().getId() != targetEntityId) {
            return;
        }

        // Re-enter the usual Minecraft attack path once. The guard prevents
        // this follow-up from queuing another follow-up of its own.
        doubleclick$executingQueuedAttack = true;
        try {
            ((MinecraftClientInvoker) (Object) this).doubleclick$invokeDoAttack();
        } finally {
            doubleclick$executingQueuedAttack = false;
        }
    }

    @Unique
    private static final class DoubleClick$QueuedAttack {
        private final int targetEntityId;
        private int ticksRemaining;

        private DoubleClick$QueuedAttack(int targetEntityId, int ticksRemaining) {
            this.targetEntityId = targetEntityId;
            this.ticksRemaining = ticksRemaining;
        }
    }
}
