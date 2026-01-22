package com.creativemd.opf;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class CustomGuiHandler {

    @SideOnly(Side.CLIENT)
    public abstract SubGui downloader(EntityPlayer var1, NBTTagCompound var2);
}
