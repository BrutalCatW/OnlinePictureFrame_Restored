package com.creativemd.opf;

import java.util.ArrayList;
import java.util.Iterator;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import com.creativemd.opf.common.packet.GuiLayerPacket;
import com.creativemd.opf.common.packet.GuiUpdatePacket;
import com.creativemd.opf.common.packet.PacketHandler;

import cpw.mods.fml.common.FMLCommonHandler;

public abstract class SubContainer {

    private final CreativeCoreEventBus renderDistance;
    public EntityPlayer downloader;
    public ContainerSub texture;
    public ArrayList<ContainerControl> failed = new ArrayList();

    public SubContainer(EntityPlayer player) {
        this.downloader = player;
        this.renderDistance = new CreativeCoreEventBus();
        this.renderDistance.downloader((Object) this);
    }

    private int owner() {
        return this.texture.downloader.indexOf(this);
    }

    public void downloader(NBTTagCompound nbt, boolean isPacket) {
        if (!isPacket) {
            PacketHandler.sendPacketToServer(new GuiLayerPacket(nbt, this.owner(), true));
        }

        this.failed();
        this.texture.downloader.remove(this);
    }

    public void texture(NBTTagCompound nbt, boolean isPacket) {
        if (!isPacket) {
            PacketHandler.sendPacketToServer(new GuiLayerPacket(nbt, this.owner(), false));
        }

    }

    void downloader() {
        this.texture();
        this.creator();
    }

    private void creator() {
        ContainerControl control;
        for (Iterator iter = this.failed.iterator(); iter.hasNext(); control.texture = this) {
            control = (ContainerControl) iter.next();
        }

    }

    public abstract void texture();

    public abstract void downloader(int var1, NBTTagCompound var2, EntityPlayer var3);

    void failed() {
        Iterator var1 = this.failed.iterator();

        while (var1.hasNext()) {
            ContainerControl control = (ContainerControl) var1.next();
            control.renderDistance();
        }

        this.renderDistance.texture();
    }

    void renderDistance() {
        if (FMLCommonHandler.instance().getEffectiveSide().isServer()) {
            PacketHandler.sendPacketToPlayer(
                    new GuiUpdatePacket(new NBTTagCompound(), true, this.owner()),
                    (EntityPlayerMP) this.downloader);
        }

    }

    void url() {
        Iterator var1 = this.failed.iterator();

        while (var1.hasNext()) {
            ContainerControl control = (ContainerControl) var1.next();
            control.texture();
        }

    }
}
