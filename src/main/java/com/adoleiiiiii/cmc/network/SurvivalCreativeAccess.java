package com.adoleiiiiii.cmc.network;

import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameMode;

/**
 * 判定生存/冒险玩家是否可使用创造式便捷功能（中键选取、物品栏复制等）。
 */
public final class SurvivalCreativeAccess {

    private SurvivalCreativeAccess() {
    }

    /**
     * 服务端：当前游戏模式是否允许使用创造式便捷功能。
     *
     * @param player 服务端玩家
     * @return 生存或冒险模式返回 true
     */
    public static boolean isDisabled(ServerPlayerEntity player) {
        GameMode mode = player.interactionManager.getGameMode();
        return mode != GameMode.SURVIVAL && mode != GameMode.ADVENTURE;
    }
}
