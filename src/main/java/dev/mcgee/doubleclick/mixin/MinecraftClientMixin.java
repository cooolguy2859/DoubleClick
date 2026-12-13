package dev.mcgee.doubleclick.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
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

/**
 * Queues one normal follow-up attack for each manual axe attack that begins
 * while the crosshair target is actively blocking with a shield.
 *
 * The queued attack executes two client ticks later, provided the same target
 * is still under the crosshair and the player is still holding an axe.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;
    @Shadow @Nullable public Screen currentScreen;
    @Shadow @Nullable public HitResult crosshairTarget;

    @Unique
    private final List<DoubleClick$QueuedAttack> doubleclick$queuedAttacks = new ArrayList<>();

    @Unique
    private boolean doubleclick$executingQueuedAttack;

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

    @Inject(method = "tick", at = @At("TAIL"))
    private void doubleclick$processQueuedAttacks(CallbackInfo ci) {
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
        if (player == null || currentScreen != null
                || !(player.getMainHandStack().getItem() instanceof AxeItem)
                || !(crosshairTarget instanceof EntityHitResult entityHit)) {
            return;
        }

        Entity target = player.getWorld().getEntityById(targetEntityId);
        if (target == null || !target.isAlive()
                || entityHit.getEntity().getId() != targetEntityId) {
            return;
        }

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
