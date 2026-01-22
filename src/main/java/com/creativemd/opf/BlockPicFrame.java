package com.creativemd.opf;

import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Block class for picture frames Handles block placement, breaking, and GUI interaction
 */
public class BlockPicFrame extends BlockContainer implements IGuiCreator {

    public EntityPlayer lastClickedPlayer;

    public BlockPicFrame() {
        super(Material.rock);
        this.setCreativeTab(CreativeTabs.tabDecorations);
        this.setHardness(1.0F);
        this.setResistance(2000.0F);
        this.setBlockTextureName("opframe:opframe");
        this.setHarvestLevel("pickaxe", 1);
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return null;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase placer, ItemStack stack) {
        if (!world.isRemote) {
            NBTTagCompound tagCompound = stack.getTagCompound();
            TileEntity te = world.getTileEntity(x, y, z);

            if (te instanceof TileEntityPicFrame) {
                TileEntityPicFrame teFrame = (TileEntityPicFrame) te;

                if (tagCompound != null) {
                    teFrame.setUrl(tagCompound.getString("url"));
                    teFrame.setCreator(tagCompound.getString("creator"));
                    teFrame.setSizeX(tagCompound.getFloat("sizeX"));
                    teFrame.setSizeY(tagCompound.getFloat("sizeY"));
                    teFrame.setRenderDistance(tagCompound.getInteger("render"));
                    teFrame.setOffsetX(tagCompound.getByte("offsetX"));
                    teFrame.setOffsetY(tagCompound.getByte("offsetY"));
                    teFrame.setVisibleFrame(tagCompound.getBoolean("visibleFrame"));
                }

                if (placer instanceof EntityPlayer) {
                    teFrame.setOwner(((EntityPlayer) placer).getGameProfile().getName());
                }
            }
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!world.isRemote) {
            TileEntity te = world.getTileEntity(x, y, z);

            if (te instanceof TileEntityPicFrame) {
                TileEntityPicFrame teFrame = (TileEntityPicFrame) te;
                Random rand = new Random();
                float randX = rand.nextFloat() * 0.8F + 0.1F;
                float randY = rand.nextFloat() * 0.8F + 0.1F;
                float randZ = rand.nextFloat() * 0.8F + 0.1F;

                ItemStack item = new ItemStack(Item.getItemFromBlock(this), 1, 0);
                item.setStackDisplayName("§c" + teFrame.getUrl());

                EntityItem entityItem = new EntityItem(
                        world,
                        (double) ((float) x + randX),
                        (double) ((float) y + randY),
                        (double) ((float) z + randZ),
                        item.copy());

                NBTTagCompound tagCompound = saveFrameDataToItem(teFrame, entityItem);
                entityItem.getEntityItem().setTagCompound(tagCompound);
                world.spawnEntityInWorld(entityItem);
            }
        }

        super.breakBlock(world, x, y, z, block, meta);
    }

    /**
     * Save frame data to item NBT when breaking block
     */
    private static NBTTagCompound saveFrameDataToItem(TileEntityPicFrame teFrame, EntityItem entityItem) {
        String pictureUrl = teFrame.getUrl();
        String creator = teFrame.getCreator();
        float sizeX = teFrame.getSizeX();
        float sizeY = teFrame.getSizeY();
        int renderDistance = teFrame.getRenderDistance();
        byte posX = teFrame.getOffsetX();
        byte posY = teFrame.getOffsetY();
        boolean isBlockVisible = teFrame.isVisibleFrame();

        NBTTagCompound tagCompound = entityItem.getEntityItem().getTagCompound();
        if (tagCompound == null) {
            tagCompound = new NBTTagCompound();
        }

        if (tagCompound.getString("url") != null) {
            tagCompound.setString("url", pictureUrl);
            tagCompound.setString("creator", creator);
            tagCompound.setFloat("sizeX", sizeX);
            tagCompound.setFloat("sizeY", sizeY);
            tagCompound.setInteger("render", renderDistance);
            tagCompound.setByte("offsetX", posX);
            tagCompound.setByte("offsetY", posY);
            tagCompound.setBoolean("visibleFrame", isBlockVisible);
        }

        return tagCompound;
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public AxisAlignedBB getSelectedBoundingBoxFromPool(World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);

        if (te instanceof TileEntityPicFrame) {
            TileEntityPicFrame tileEntityPicFrame = (TileEntityPicFrame) te;
            return tileEntityPicFrame.getBoundingBox();
        } else {
            ForgeDirection direction = ForgeDirection.getOrientation(world.getBlockMetadata(x, y, z));
            CubeObject cube = new CubeObject(0.0D, 0.0D, 0.0D, 0.05D, 1.0D, 1.0D);
            return CubeObject.rotateCube(cube, direction).toAABB()
                    .getOffsetBoundingBox((double) x, (double) y, (double) z);
        }
    }

    @SideOnly(Side.CLIENT)
    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float offX,
            float offY, float offZ) {
        if (!world.isRemote && Utils.hasUsePermission(player)) {
            player.openGui(OPFrame.instance, 0, world, x, y, z);
            this.lastClickedPlayer = player;
        }

        return true;
    }

    @Override
    public int onBlockPlaced(World world, int x, int y, int z, int side, float offX, float offY, float offZ, int meta) {
        return side;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @SideOnly(Side.CLIENT)
    @Override
    public int getRenderType() {
        return OPFrameClient.renderID;
    }

    @Override
    public boolean isNormalCube() {
        return false;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileEntityPicFrame();
    }

    @SideOnly(Side.CLIENT)
    @Override
    public SubGui createGui(EntityPlayer player, ItemStack stack, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileEntityPicFrame ? new SubGuiPic((TileEntityPicFrame) te, player) : null;
    }

    @Override
    public SubContainer createContainer(EntityPlayer player, ItemStack stack, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileEntityPicFrame ? new SubContainerPic((TileEntityPicFrame) te, player) : null;
    }

    // Alias methods for obfuscated code compatibility
    @SideOnly(Side.CLIENT)
    public SubGui downloader(EntityPlayer player, ItemStack stack, World world, int x, int y, int z) {
        return createGui(player, stack, world, x, y, z);
    }

    public SubContainer texture(EntityPlayer player, ItemStack stack, World world, int x, int y, int z) {
        return createContainer(player, stack, world, x, y, z);
    }
}
