package com.adoleiiiiii.cmc.mixin;

import com.adoleiiiiii.cmc.network.SurvivalCreativeAccess;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 在生存/冒险模式下为 CLONE 与 QUICK_CRAFT 槽位操作启用创造模式物品栏逻辑。
 */
@Mixin(ScreenHandler.class)
public abstract class ScreenHandlerMixin {

    @Unique
    private boolean firecore$survivalCreativeSlotClick;

    /**
     * 在处理 CLONE / QUICK_CRAFT 前临时启用创造能力，以复用原版分配逻辑。
     */
    @Inject(method = "internalOnSlotClick", at = @At("HEAD"))
    private void firecore$beforeSlotClick(
            int slotIndex,
            int button,
            SlotActionType actionType,
            PlayerEntity player,
            CallbackInfo ci
    ) {
        if (!(player instanceof ServerPlayerEntity serverPlayer) || SurvivalCreativeAccess.isDisabled(serverPlayer)) {
            return;
        }
        if (actionType != SlotActionType.CLONE && actionType != SlotActionType.QUICK_CRAFT) {
            return;
        }
        if (serverPlayer.getAbilities().creativeMode) {
            return;
        }
        firecore$survivalCreativeSlotClick = true;
        serverPlayer.getAbilities().creativeMode = true;
    }

    /**
     * 恢复创造能力标记，并补全原版 CLONE 未覆盖的「光标有物 + 空槽」复制。
     */
    @Inject(method = "internalOnSlotClick", at = @At("RETURN"))
    private void firecore$afterSlotClick(
            int slotIndex,
            int button,
            SlotActionType actionType,
            PlayerEntity player,
            CallbackInfo ci
    ) {
        if (actionType == SlotActionType.CLONE) {
            applyCloneToEmptySlot((ScreenHandler) (Object) this, slotIndex, player);
        }

        if (firecore$survivalCreativeSlotClick && player instanceof ServerPlayerEntity serverPlayer) {
            serverPlayer.getAbilities().creativeMode = false;
            firecore$survivalCreativeSlotClick = false;
        }
    }

    /**
     * 光标持物时对空白槽位中键复制：放入满堆叠副本且不消耗光标物品。
     *
     * @param handler   当前界面处理器
     * @param slotIndex 槽位索引
     * @param player    玩家
     */
    @Unique
    private static void applyCloneToEmptySlot(ScreenHandler handler, int slotIndex, PlayerEntity player) {
        if (!(player instanceof ServerPlayerEntity serverPlayer) || SurvivalCreativeAccess.isDisabled(serverPlayer)) {
            return;
        }
        if (slotIndex < 0 || slotIndex >= handler.slots.size()) {
            return;
        }

        ItemStack cursor = handler.getCursorStack();
        if (cursor.isEmpty()) {
            return;
        }

        Slot slot = handler.getSlot(slotIndex);
        if (slot == null || slot.hasStack()) {
            return;
        }

        if (!slot.canInsert(cursor)) {
            return;
        }

        ItemStack copy = cursor.copy();
        int maxCount = Math.min(copy.getMaxCount(), slot.getMaxItemCount(copy));
        copy.setCount(maxCount);
        slot.setStack(copy);
        handler.sendContentUpdates();
    }
}
