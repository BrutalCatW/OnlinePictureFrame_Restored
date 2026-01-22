package com.creativemd.opf.common.packet;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import com.creativemd.opf.ContainerControl;
import com.creativemd.opf.ContainerSub;
import com.creativemd.opf.SubContainer;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public class ContainerControlUpdatePacket extends CreativeCorePacket {

    private NBTTagCompound downloader;
    private int texture;
    private int failed;

    public ContainerControlUpdatePacket() {}

    public ContainerControlUpdatePacket(int layer, int id, NBTTagCompound value) {
        this.downloader = value;
        this.texture = id;
        this.failed = layer;
    }

    public void writeBytes(ByteBuf bytes) {
        ByteBufUtils.writeTag(bytes, this.downloader);
        bytes.writeInt(this.texture);
        bytes.writeInt(this.failed);
    }

    public void readBytes(ByteBuf bytes) {
        this.downloader = ByteBufUtils.readTag(bytes);
        this.texture = bytes.readInt();
        this.failed = bytes.readInt();
    }

    @SideOnly(Side.CLIENT)
    public void executeClient(EntityPlayer player) {
        if (player.openContainer instanceof ContainerSub
                && ((SubContainer) ((ContainerSub) player.openContainer).downloader.get(this.failed)).failed.size()
                        > this.texture) {
            ((ContainerControl) ((SubContainer) ((ContainerSub) player.openContainer).downloader
                    .get(this.failed)).failed.get(this.texture)).downloader(this.downloader);
        }

    }

    public void executeServer(EntityPlayer player) {
        if (player.openContainer instanceof ContainerSub
                && ((SubContainer) ((ContainerSub) player.openContainer).downloader.get(this.failed)).failed.size()
                        > this.texture) {
            ((ContainerControl) ((SubContainer) ((ContainerSub) player.openContainer).downloader
                    .get(this.failed)).failed.get(this.texture)).downloader(this.downloader);
        }

    }
}
