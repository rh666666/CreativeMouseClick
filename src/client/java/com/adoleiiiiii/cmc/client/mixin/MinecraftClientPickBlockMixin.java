package com.adoleiiiiii.cmc.client.mixin;

import com.adoleiiiiii.cmc.client.network.PickBlockClientNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在生存/冒险模式下拦截原版中键选取，改由服务端权威处理并同步物品栏。
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientPickBlockMixin {

    /**
     * 生存与冒险模式下将中键选取转发至服务端（或单机集成服务器直接执行）。
     */
    @Inject(method = "doItemPick", at = @At("HEAD"), cancellable = true)
    private void firecore$redirectSurvivalPickBlock(CallbackInfo ci) {
        MinecraftClient client = (MinecraftClient) (Object) this;
        ClientPlayerEntity player = client.player;
        if (player == null || player.isCreative() || player.isSpectator()) {
            return;
        }

        HitResult hitResult = client.crosshairTarget;
        if (hitResult == null) {
            return;
        }

        if (hitResult.getType() == HitResult.Type.BLOCK) {
            BlockPos pos = ((BlockHitResult) hitResult).getBlockPos();
            PickBlockClientNetworking.requestBlockPick(pos);
            ci.cancel();
        } else if (hitResult.getType() == HitResult.Type.ENTITY) {
            int entityId = ((EntityHitResult) hitResult).getEntity().getId();
            PickBlockClientNetworking.requestEntityPick(entityId);
            ci.cancel();
        }
    }
}
