package com.creativemd.opf;

import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class ContainerControl {

    @SideOnly(Side.CLIENT)
    public GuiControl downloader;
    SubContainer texture;

    @SideOnly(Side.CLIENT)
    public void downloader() {
        if (FMLCommonHandler.instance().getEffectiveSide().isClient()) {
            this.downloader = this.failed();
        }

    }

    void texture() {}

    @SideOnly(Side.CLIENT)
    public abstract GuiControl failed();

    void renderDistance() {}

    public abstract void downloader(NBTTagCompound var1);
}
