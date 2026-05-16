package com.adoleiiiiii.cmc.client.network;

import net.minecraft.client.network.ClientPlayerEntity;

/**
 * 客户端判定是否启用创造式物品栏便捷操作。
 */
public final class SurvivalCreativeAccessClient {

    private SurvivalCreativeAccessClient() {
    }

    /**
     * 当前玩家是否允许使用创造式物品栏操作。
     *
     * @param player 客户端玩家
     * @return 生存或冒险且非旁观返回 true
     */
    public static boolean isEnabled(ClientPlayerEntity player) {
        return !player.isCreative() && !player.isSpectator();
    }
}
