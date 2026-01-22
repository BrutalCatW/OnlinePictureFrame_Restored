package com.creativemd.opf;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Interface for objects that can create GUIs
 */
public interface IGuiCreator {

    @SideOnly(Side.CLIENT)
    SubGui createGui(EntityPlayer player, ItemStack stack, World world, int x, int y, int z);

    SubContainer createContainer(EntityPlayer player, ItemStack stack, World world, int x, int y, int z);

    // Alias methods for obfuscated code compatibility
    @SideOnly(Side.CLIENT)
    SubGui downloader(EntityPlayer player, ItemStack stack, World world, int x, int y, int z);

    SubContainer texture(EntityPlayer player, ItemStack stack, World world, int x, int y, int z);
}
