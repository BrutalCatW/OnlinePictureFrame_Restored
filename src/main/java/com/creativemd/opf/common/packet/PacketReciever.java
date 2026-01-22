package com.creativemd.opf.common.packet;

import net.minecraft.client.Minecraft;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class PacketReciever implements IMessageHandler<CreativeMessageHandler, IMessage> {

    @SideOnly(Side.CLIENT)
    public void executeClient(IMessage message) {
        if (message instanceof CreativeMessageHandler && ((CreativeMessageHandler) message).downloader != null) {
            ((CreativeMessageHandler) message).downloader.executeClient(Minecraft.getMinecraft().thePlayer);
        }

    }

    public CreativeMessageHandler onMessage(CreativeMessageHandler message, MessageContext ctx) {
        if (FMLCommonHandler.instance().getEffectiveSide() == Side.CLIENT) {
            this.executeClient(message);
        } else if (message != null && message.downloader != null) {
            message.downloader.executeServer(ctx.getServerHandler().playerEntity);
        }

        return null;
    }
}
