package com.adoleiiiiii.cmc.client.mixin;

import com.adoleiiiiii.cmc.client.network.SurvivalCreativeAccessClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 在生存/冒险模式下将物品栏界面视为创造模式物品栏，以启用中键复制与拖动批量复制。
 */
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {

    /**
     * 使 HandledScreen 在生存模式下走创造物品栏的点击与拖动分支。
     *
     * @param manager 客户端交互管理器
     * @return 若玩家可使用创造式物品栏功能则返回 true
     */
    @Redirect(
            method = "mouseClicked",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerInteractionManager;hasCreativeInventory()Z"
            )
    )
    private boolean cmc$hasCreativeInventoryForSurvival(ClientPlayerInteractionManager manager) {
        if (manager.hasCreativeInventory()) {
            return true;
        }
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity player = client.player;
        return player != null && SurvivalCreativeAccessClient.isEnabled(player);
    }
}
