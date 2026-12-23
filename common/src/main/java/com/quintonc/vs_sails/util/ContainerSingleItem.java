package com.quintonc.vs_sails.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Minecraft only ships net.minecraft.world.ticks.ContainerSingleItem from 1.19.4 on.
 */
public interface ContainerSingleItem extends Container {
    @Override
    default int getContainerSize() {
        return 1;
    }

    @Override
    default boolean isEmpty() {
        return this.getFirstItem().isEmpty();
    }

    @Override
    default void clearContent() {
        this.removeFirstItem();
    }

    default ItemStack getFirstItem() {
        return this.getItem(0);
    }

    default ItemStack removeFirstItem() {
        return this.removeItemNoUpdate(0);
    }

    @Override
    default ItemStack removeItemNoUpdate(int slot) {
        return this.removeItem(slot, this.getMaxStackSize());
    }

    static boolean stillValidBlockEntity(BlockEntity blockEntity, Player player) {
        Level level = blockEntity.getLevel();
        BlockPos pos = blockEntity.getBlockPos();
        if (level == null || level.getBlockEntity(pos) != blockEntity) {
            return false;
        }
        return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
    }
}
