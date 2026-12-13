package dev.mcgee.doubleclick.mixin;

import dev.mcgee.doubleclick.DoubleClickClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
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

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow @Nullable public ClientPlayerEntity player;
    @Shadow @Nullable public Screen currentScreen;
    @Shadow public HitResult crosshairTarget;

    @Unique private boolean doubleclick$queuedSecondAttack;
    @Unique private boolean doubleclick$executingSecondAttack;

    @Inject(method = "doAttack", at = @At("HEAD"))
    private void doubleclick$queueSecondAttack(CallbackInfoReturnable<Boolean> cir) {
        if (doubleclick$executingSecondAttack || !DoubleClickClient.isEnabled()) {
            return;
        }
        if (player == null || currentScreen != null) {
            return;
        }
        if (!(player.getMainHandStack().getItem() instanceof AxeItem)) {
            return;
        }
        if (!(crosshairTarget instanceof EntityHitResult entityHit)) {
            return;
        }
        if (!(entityHit.getEntity() instanceof PlayerEntity target)) {
            return;
        }

        // Only activate when the targeted player is actively using a shield.
        if (target.isBlocking() && target.getActiveItem().isOf(Items.SHIELD)) {
            doubleclick$queuedSecondAttack = true;
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void doubleclick$runSecondAttack(CallbackInfo ci) {
        if (!doubleclick$queuedSecondAttack) {
            return;
        }

        doubleclick$queuedSecondAttack = false;
        if (player == null || currentScreen != null
                || !(player.getMainHandStack().getItem() instanceof AxeItem)) {
            return;
        }

        // Invoke the normal client attack path once. Minecraft/server cooldowns
        // remain in effect; this does not alter packets or attack reach.
        doubleclick$executingSecondAttack = true;
        try {
            ((MinecraftClientInvoker) (Object) this).doubleclick$invokeDoAttack();
        } finally {
            doubleclick$executingSecondAttack = false;
        }
    }
}
