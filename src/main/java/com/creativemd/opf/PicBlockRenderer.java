package com.creativemd.opf;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;

public class PicBlockRenderer implements ISimpleBlockRenderingHandler {

    public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
        ArrayList<CubeObject> cubes = new ArrayList();
        cubes.add(new CubeObject(0.0D, 0.0D, 0.0D, 0.05D, 1.0D, 1.0D, Blocks.planks));
        BlockRenderHelper.downloader(renderer, cubes, block);
    }

    public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId,
            RenderBlocks renderer) {
        ArrayList<CubeObject> cubes = new ArrayList();
        cubes.add(new CubeObject(0.0D, 0.0D, 0.0D, 0.03D, 1.0D, 1.0D, Blocks.planks));
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileEntityPicFrame && ((TileEntityPicFrame) te).visibleFrame) {
            BlockRenderHelper.downloader(
                    cubes,
                    x,
                    y,
                    z,
                    block,
                    renderer,
                    ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z)));
        }

        return true;
    }

    public boolean shouldRender3DInInventory(int modelId) {
        return true;
    }

    public int getRenderId() {
        return OPFrameClient.downloader;
    }
}
