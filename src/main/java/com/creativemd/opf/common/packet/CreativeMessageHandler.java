package com.creativemd.opf.common.packet;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import io.netty.buffer.ByteBuf;

public class CreativeMessageHandler implements IMessage {

    public CreativeCorePacket downloader = null;

    public CreativeMessageHandler() {}

    public CreativeMessageHandler(CreativeCorePacket packet) {
        this.downloader = packet;
    }

    public void fromBytes(ByteBuf buf) {
        String id = ByteBufUtils.readUTF8String(buf);
        Class<?> PacketClass = CreativeCorePacket.getClassByID(id);
        this.downloader = null;

        try {
            this.downloader = (CreativeCorePacket) PacketClass.getConstructor().newInstance();
        } catch (Exception var5) {}

        if (this.downloader != null) {
            this.downloader.readBytes(buf);
        }

    }

    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeUTF8String(buf, CreativeCorePacket.getIDByClass(this.downloader));
        this.downloader.writeBytes(buf);
    }
}
