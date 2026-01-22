package com.creativemd.opf.common.packet;

import java.util.ArrayList;
import java.util.Iterator;

import net.minecraft.entity.player.EntityPlayerMP;

import com.creativemd.opf.OPFrame;

public class PacketHandler {

    public static void sendPacketToAllPlayers(CreativeCorePacket packet) {
        OPFrame.texture.sendToAll(new CreativeMessageHandler(packet));
    }

    public static void sendPacketToServer(CreativeCorePacket packet) {
        OPFrame.texture.sendToServer(new CreativeMessageHandler(packet));
    }

    public static void sendPacketsToAllPlayers(ArrayList<CreativeCorePacket> packets) {
        Iterator var1 = packets.iterator();

        while (var1.hasNext()) {
            CreativeCorePacket packet = (CreativeCorePacket) var1.next();
            sendPacketToAllPlayers(packet);
        }

    }

    public static void sendPacketToPlayer(CreativeCorePacket packet, EntityPlayerMP player) {
        OPFrame.texture.sendTo(new CreativeMessageHandler(packet), player);
    }
}
