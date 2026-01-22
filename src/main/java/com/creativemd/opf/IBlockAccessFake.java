package com.creativemd.opf;

import net.minecraft.block.Block;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class IBlockAccessFake implements IBlockAccess {

    public IBlockAccess downloader;
    public int texture = -1;

    public IBlockAccessFake(IBlockAccess world) {
        this.downloader = world;
    }

    public Block getBlock(int x, int y, int z) {
        return this.downloader.getBlock(x, y, z);
    }

    public TileEntity getTileEntity(int x, int y, int z) {
        return this.downloader.getTileEntity(x, y, z);
    }

    @SideOnly(Side.CLIENT)
    public int getLightBrightnessForSkyBlocks(int x, int y, int z, int side) {
        return this.downloader.getLightBrightnessForSkyBlocks(x, y, z, side);
    }

    public int getBlockMetadata(int x, int y, int z) {
        return this.texture != -1 ? this.texture : this.downloader.getBlockMetadata(x, y, z);
    }

    public int isBlockProvidingPowerTo(int x, int y, int z, int side) {
        return this.downloader.isBlockProvidingPowerTo(x, y, z, side);
    }

    public boolean isAirBlock(int x, int y, int z) {
        return this.downloader.isAirBlock(x, y, z);
    }

    @SideOnly(Side.CLIENT)
    public BiomeGenBase getBiomeGenForCoords(int x, int z) {
        return this.downloader.getBiomeGenForCoords(x, z);
    }

    @SideOnly(Side.CLIENT)
    public int getHeight() {
        return this.downloader.getHeight();
    }

    @SideOnly(Side.CLIENT)
    public boolean extendedLevelsInChunkCache() {
        return this.downloader.extendedLevelsInChunkCache();
    }

    public boolean isSideSolid(int x, int y, int z, ForgeDirection side, boolean _default) {
        return this.downloader.isSideSolid(x, y, z, side, _default);
    }
}
