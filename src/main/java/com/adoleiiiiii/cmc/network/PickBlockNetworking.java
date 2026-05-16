package com.adoleiiiiii.cmc.network;

import com.adoleiiiiii.cmc.CreativeMouseClick;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

/**
 * 生存模式中键选取方块的服务端网络通道注册与报文解析。
 */
public final class PickBlockNetworking {

    /** 客户端到服务端的中键选取通道标识。 */
    public static final Identifier PICK_BLOCK_CHANNEL = Identifier.of(CreativeMouseClick.MOD_ID, "pick_block");

    /** 报文类型：选取方块。 */
    public static final byte TYPE_BLOCK = 0;

    /** 报文类型：选取实体。 */
    public static final byte TYPE_ENTITY = 1;

    private PickBlockNetworking() {
    }

    /**
     * 在模组初始化时注册服务端全局接收器。
     */
    public static void registerServerReceivers() {
        if (PICK_BLOCK_CHANNEL != null) {
            ServerPlayNetworking.registerGlobalReceiver(PICK_BLOCK_CHANNEL, (server, player, handler, buf, responseSender) -> {
                byte type = buf.readByte();
                server.execute(() -> handlePacket(player, type, buf));
            });
        }
    }

    /**
     * 根据报文类型分派到对应的选取逻辑。
     *
     * @param player 发起请求的服务端玩家
     * @param type   报文类型
     * @param buf    剩余报文数据
     */
    private static void handlePacket(ServerPlayerEntity player, byte type, PacketByteBuf buf) {
        if (type == TYPE_BLOCK) {
            BlockPos pos = buf.readBlockPos();
            PickBlockHandler.handleBlockPick(player, pos);
        } else if (type == TYPE_ENTITY) {
            int entityId = buf.readVarInt();
            PickBlockHandler.handleEntityPick(player, entityId);
        } else {
            CreativeMouseClick.LOGGER.warn("Unknown pick block packet type: {}", type);
        }
    }

    /**
     * 构造选取方块的客户端报文。
     *
     * @param pos 目标方块坐标
     * @return 可发送的报文缓冲区
     */
    public static PacketByteBuf createBlockPacket(BlockPos pos) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(TYPE_BLOCK);
        buf.writeBlockPos(pos);
        return buf;
    }

    /**
     * 构造选取实体的客户端报文。
     *
     * @param entityId 目标实体网络 ID
     * @return 可发送的报文缓冲区
     */
    public static PacketByteBuf createEntityPacket(int entityId) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByte(TYPE_ENTITY);
        buf.writeVarInt(entityId);
        return buf;
    }
}
