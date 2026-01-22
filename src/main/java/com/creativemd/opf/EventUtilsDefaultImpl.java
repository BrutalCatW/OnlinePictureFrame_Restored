package com.creativemd.opf;

import java.util.UUID;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Default implementation - allows everything (no EventHelper mod)
 */
public class EventUtilsDefaultImpl implements IEventUtils {

    @Override
    public boolean hasPermission(@Nullable EntityPlayer player, @Nonnull String permission) {
        return true; // Allow all by default
    }

    @Override
    public boolean hasPermission(@Nullable UUID playerId, @Nonnull String permission) {
        return true;
    }

    @Override
    public boolean hasPermission(@Nullable String playerName, @Nonnull String permission) {
        return true;
    }

    // All protection checks return permissive defaults
    @Override
    public boolean canBreak(@Nonnull EntityPlayer player, int x, int y, int z) {
        return false; // No special breaking allowed
    }

    @Override
    public boolean canBreak(@Nonnull EntityPlayer player, double x, double y, double z) {
        return false;
    }

    @Override
    public boolean canAttack(@Nonnull Entity attacker, @Nonnull Entity victim) {
        return false;
    }

    @Override
    public boolean canPlace(@Nonnull EntityPlayer player, @Nullable ItemStack stack, int x, int y, int z,
            @Nonnull ForgeDirection side) {
        return false;
    }

    @Override
    public boolean canSpread(@Nonnull World world, int fromX, int fromY, int fromZ, @Nonnull ForgeDirection direction) {
        return false;
    }

    @Override
    public boolean canExplode(@Nonnull World world, int x, int y, int z) {
        return false;
    }

    @Override
    public boolean canInteract(@Nonnull EntityPlayer player, double x, double y, double z) {
        return true; // Allow interaction
    }

    @Override
    public boolean canInteract(@Nonnull EntityPlayer player, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean canUse(@Nonnull EntityPlayer player, double x, double y, double z) {
        return true; // Allow use
    }

    @Override
    public boolean canUse(@Nonnull EntityPlayer player, int x, int y, int z) {
        return true;
    }

    @Override
    public boolean canDamage(@Nonnull Entity entity) {
        return false;
    }
}
