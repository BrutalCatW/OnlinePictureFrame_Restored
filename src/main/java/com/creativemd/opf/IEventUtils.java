package com.creativemd.opf;

import java.util.UUID;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.common.Loader;

/**
 * Interface for event/permission checking with optional EventHelper mod integration
 */
public interface IEventUtils {

    static IEventUtils getInstance() {
        return Loader.isModLoaded("EventHelper") ? new EventUtilsGamerImpl() : new EventUtilsDefaultImpl();
    }

    // Permission checking
    boolean hasPermission(@Nullable EntityPlayer player, @Nonnull String permission);

    boolean hasPermission(@Nullable UUID playerId, @Nonnull String permission);

    boolean hasPermission(@Nullable String playerName, @Nonnull String permission);

    // Protection/interaction checks (stubs for EventHelper compatibility)
    boolean canBreak(@Nonnull EntityPlayer player, int x, int y, int z);

    boolean canBreak(@Nonnull EntityPlayer player, double x, double y, double z);

    boolean canAttack(@Nonnull Entity attacker, @Nonnull Entity victim);

    boolean canPlace(@Nonnull EntityPlayer player, @Nullable ItemStack stack, int x, int y, int z,
            @Nonnull ForgeDirection side);

    boolean canSpread(@Nonnull World world, int fromX, int fromY, int fromZ, @Nonnull ForgeDirection direction);

    boolean canExplode(@Nonnull World world, int x, int y, int z);

    boolean canInteract(@Nonnull EntityPlayer player, double x, double y, double z);

    boolean canInteract(@Nonnull EntityPlayer player, int x, int y, int z);

    boolean canUse(@Nonnull EntityPlayer player, double x, double y, double z);

    boolean canUse(@Nonnull EntityPlayer player, int x, int y, int z);

    boolean canDamage(@Nonnull Entity entity);
}
