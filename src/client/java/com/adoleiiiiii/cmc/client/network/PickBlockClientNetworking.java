package com.adoleiiiiii.cmc.client.network;

import com.adoleiiiiii.cmc.network.PickBlockHandler;
import com.adoleiiiiii.cmc.network.PickBlockNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;

/**
 * 客户端向服务端发起中键选取请求；单机集成服务器上直接调用服务端逻辑。
 */
public final class PickBlockClientNetworking {

    private PickBlockClientNetworking() {
    }

    /**
     * 请求选取准星对准的方块。
     *
     * @param pos 目标方块坐标
     */
    public static void requestBlockPick(BlockPos pos) {
        if (tryPickOnIntegratedServer(player -> PickBlockHandler.handleBlockPick(player, pos))) {
            return;
        }
        if (PickBlockNetworking.PICK_BLOCK_CHANNEL != null) {
            ClientPlayNetworking.send(
                    PickBlockNetworking.PICK_BLOCK_CHANNEL,
                    PickBlockNetworking.createBlockPacket(pos)
            );
        }
    }

    /**
     * 请求选取准星对准的实体。
     *
     * @param entityId 目标实体网络 ID
     */
    public static void requestEntityPick(int entityId) {
        if (tryPickOnIntegratedServer(player -> PickBlockHandler.handleEntityPick(player, entityId))) {
            return;
        }
        if (PickBlockNetworking.PICK_BLOCK_CHANNEL != null) {
            ClientPlayNetworking.send(
                    PickBlockNetworking.PICK_BLOCK_CHANNEL,
                    PickBlockNetworking.createEntityPacket(entityId)
            );
        }
    }

    /**
     * 在单机集成服务器上于服务端线程直接执行选取逻辑。
     *
     * @param action 对服务端玩家执行的选取操作
     * @return 若已在集成服务器上调度执行则返回 true
     */
    private static boolean tryPickOnIntegratedServer(java.util.function.Consumer<ServerPlayerEntity> action) {
        MinecraftClient client = MinecraftClient.getInstance();
        MinecraftServer server = client.getServer();
        ClientPlayerEntity clientPlayer = client.player;
        if (server == null || clientPlayer == null) {
            return false;
        }

        ServerPlayerEntity serverPlayer = server.getPlayerManager().getPlayer(clientPlayer.getUuid());
        if (serverPlayer == null) {
            return false;
        }

        server.execute(() -> action.accept(serverPlayer));
        return true;
    }
}
