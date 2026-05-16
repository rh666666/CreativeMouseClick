package com.adoleiiiiii.cmc.network;

import com.adoleiiiiii.cmc.CreativeMouseClick;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

/**
 * 服务端权威的中键选取（创造模式行为）处理逻辑。
 */
public final class PickBlockHandler {

    /** 与创造模式一致的最大选取距离（格）。 */
    private static final double PICK_REACH = 5.0D;

    private static final double PICK_REACH_SQUARED = PICK_REACH * PICK_REACH;

    private PickBlockHandler() {
    }

    /**
     * 处理对方块的中键选取请求。
     *
     * @param player 发起请求的玩家
     * @param pos    目标方块坐标
     */
    public static void handleBlockPick(ServerPlayerEntity player, BlockPos pos) {
        if (SurvivalCreativeAccess.isDisabled(player)) {
            return;
        }

        World world = player.getWorld();
        if (!world.isChunkLoaded(pos.getX() >> 4, pos.getZ() >> 4)) {
            return;
        }

        Vec3d target = Vec3d.ofCenter(pos);
        if (isOutOfReach(player, target)) {
            return;
        }

        BlockState state = world.getBlockState(pos);
        if (state.isAir()) {
            return;
        }

        ItemStack stack = state.getBlock().getPickStack(world, pos, state);
        if (stack.isEmpty()) {
            return;
        }

        ItemStack pickStack = stack.copy();
        copyBlockEntityDataToStack(world, pos, pickStack);
        applyPickBlock(player, pickStack);
    }

    /**
     * 处理对实体的中键选取请求。
     *
     * @param player   发起请求的玩家
     * @param entityId 目标实体网络 ID
     */
    public static void handleEntityPick(ServerPlayerEntity player, int entityId) {
        if (SurvivalCreativeAccess.isDisabled(player)) {
            return;
        }

        Entity entity = player.getWorld().getEntityById(entityId);
        if (entity == null) {
            return;
        }

        if (isOutOfReach(player, entity.getPos())) {
            return;
        }

        ItemStack stack = entity.getPickBlockStack();
        if (stack != null && stack.isEmpty()) {
            return;
        }

        if (stack != null) {
            applyPickBlock(player, stack.copy());
        }
    }

    /**
     * 判断目标点是否超出玩家可选取距离。
     *
     * @param player 玩家
     * @param target 目标世界坐标
     * @return 超出范围返回 true
     */
    private static boolean isOutOfReach(ServerPlayerEntity player, Vec3d target) {
        return player.getEyePos().squaredDistanceTo(target) > PICK_REACH_SQUARED;
    }

    /**
     * 将方块实体 NBT 写入物品栈。
     *
     * @param world 世界
     * @param pos   方块坐标
     * @param stack 待写入的物品栈
     */
    private static void copyBlockEntityDataToStack(World world, BlockPos pos, ItemStack stack) {
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity == null) {
            return;
        }
        blockEntity.setStackNbt(stack);
    }

    /**
     * 在服务端物品栏中应用创造模式式中键选取，并同步到客户端。
     *
     * @param player 服务端玩家
     * @param stack  要选取的物品栈
     */
    private static void applyPickBlock(ServerPlayerEntity player, ItemStack stack) {
        try {
            ItemStack pickStack = stack.copy();
            if (pickStack.getCount() < pickStack.getMaxCount()) {
                pickStack.setCount(pickStack.getMaxCount());
            }

            PlayerInventory inventory = player.getInventory();
            int existingSlot = inventory.getSlotWithStack(pickStack);

            if (existingSlot != -1) {
                if (PlayerInventory.isValidHotbarIndex(existingSlot)) {
                    inventory.selectedSlot = existingSlot;
                } else {
                    inventory.swapSlotWithHotbar(existingSlot);
                }
            } else {
                int emptySlot = inventory.getEmptySlot();
                if (emptySlot != -1) {
                    inventory.setStack(emptySlot, pickStack);
                } else {
                    inventory.setStack(inventory.selectedSlot, pickStack);
                }
            }

            inventory.updateItems();
            player.playerScreenHandler.onContentChanged(inventory);
            player.playerScreenHandler.sendContentUpdates();
            if (player.currentScreenHandler != player.playerScreenHandler) {
                player.currentScreenHandler.copySharedSlots(player.playerScreenHandler);
                player.currentScreenHandler.sendContentUpdates();
            }
        } catch (Exception exception) {
            CreativeMouseClick.LOGGER.error("Failed to apply pick block for player {}", player.getName().getString(), exception);
        }
    }
}
