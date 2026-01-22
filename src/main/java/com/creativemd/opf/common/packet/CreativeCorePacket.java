package com.creativemd.opf.common.packet;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map.Entry;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;

public abstract class CreativeCorePacket {

    private static final HashMap<String, Class<?>> downloader = new HashMap();

    public static void registerPacket(Class<?> PacketClass, String id) {
        downloader.put(id, PacketClass);
    }

    static Class<?> getClassByID(String id) {
        return (Class) downloader.get(id);
    }

    private static String getIDByClass(Class<?> packet) {
        Iterator var1 = downloader.entrySet().iterator();

        while (var1.hasNext()) {
            Entry<String, Class<?>> entry = (Entry) var1.next();
            if (entry.getValue() == packet) {
                return (String) entry.getKey();
            }
        }

        return "";
    }

    static String getIDByClass(CreativeCorePacket packet) {
        return getIDByClass(packet.getClass());
    }

    public static void writeNBT(ByteBuf buf, NBTTagCompound nbt) {
        ByteBufUtils.writeTag(buf, nbt);
    }

    public static NBTTagCompound readNBT(ByteBuf buf) {
        return ByteBufUtils.readTag(buf);
    }

    public abstract void writeBytes(ByteBuf var1);

    public abstract void readBytes(ByteBuf var1);

    @SideOnly(Side.CLIENT)
    public abstract void executeClient(EntityPlayer var1);

    public abstract void executeServer(EntityPlayer var1);
}
