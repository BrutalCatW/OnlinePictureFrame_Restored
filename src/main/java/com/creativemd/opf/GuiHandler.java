package com.creativemd.opf;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    public static ArrayList<ContainerSub> downloader = new ArrayList();

    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityPicFrame && id == 0) {
            Block block = world.getBlock(x, y, z);
            ContainerSub container = new ContainerSub(
                    player,
                    (TileEntityPicFrame) te,
                    ((IGuiCreator) block).texture(player, (ItemStack) null, world, x, y, z));
            container.failed = new ChunkCoordinates(x, y, z);
            downloader.add(container);
            return container;
        } else {
            return null;
        }
    }

    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityPicFrame && id == 0) {
            Block block = world.getBlock(x, y, z);
            if (block instanceof IGuiCreator) {
                return new GuiContainerSub(
                        player,
                        (TileEntityPicFrame) te,
                        ((IGuiCreator) block).downloader(player, (ItemStack) null, world, x, y, z),
                        ((IGuiCreator) block).texture(player, (ItemStack) null, world, x, y, z));
            }
        }

        return null;
    }
}
