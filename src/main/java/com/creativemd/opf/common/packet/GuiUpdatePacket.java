package com.creativemd.opf.common.packet;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import com.creativemd.opf.ContainerSub;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class GuiUpdatePacket extends CreativeCorePacket {

    NBTTagCompound downloader;
    private boolean texture;
    private int failed;

    public GuiUpdatePacket() {}

    public GuiUpdatePacket(NBTTagCompound value, boolean isOpening, int layer) {
        this.downloader = value;
        this.texture = isOpening;
        this.failed = layer;
    }

    public void writeBytes(ByteBuf bytes) {
        ByteBufUtils.writeTag(bytes, this.downloader);
        bytes.writeBoolean(this.texture);
        bytes.writeInt(this.failed);
    }

    public void readBytes(ByteBuf bytes) {
        this.downloader = ByteBufUtils.readTag(bytes);
        this.texture = bytes.readBoolean();
        this.failed = bytes.readInt();
    }

    @SideOnly(Side.CLIENT)
    public void executeClient(EntityPlayer player) {
        if (player.openContainer instanceof ContainerSub && !this.texture) {
            ((ContainerSub) player.openContainer).texture.downloader().renderDistance();
        }

    }

    public void executeServer(EntityPlayer player) {}
}
