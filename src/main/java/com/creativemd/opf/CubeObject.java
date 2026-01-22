package com.creativemd.opf;

import net.minecraft.block.Block;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.IIcon;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

/**
 * Represents a 3D cube with position and optional texture/block data
 */
public class CubeObject {

    // Using obfuscated names for now for compatibility with other files
    public IIcon downloader; // icon
    public Block texture; // block
    public int failed; // meta
    public double renderDistance; // minX
    public double url; // minY
    public double owner; // minZ
    public double creator; // maxX
    public double sizeX; // maxY
    public double sizeY; // maxZ

    public CubeObject(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        this.failed = -1;
        this.renderDistance = minX;
        this.url = minY;
        this.owner = minZ;
        this.creator = maxX;
        this.sizeX = maxY;
        this.sizeY = maxZ;
    }

    public CubeObject() {
        this(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D);
    }

    private CubeObject(CubeObject cube) {
        this(cube.renderDistance, cube.url, cube.owner, cube.creator, cube.sizeX, cube.sizeY, cube);
    }

    private CubeObject(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, CubeObject cube) {
        this(minX, minY, minZ, maxX, maxY, maxZ);
        this.texture = cube.texture;
        this.downloader = cube.downloader;
    }

    public CubeObject(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, IIcon icon) {
        this(minX, minY, minZ, maxX, maxY, maxZ);
        this.downloader = icon;
    }

    public CubeObject(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Block block) {
        this(minX, minY, minZ, maxX, maxY, maxZ);
        this.texture = block;
    }

    public CubeObject(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Block block,
            int meta) {
        this(minX, minY, minZ, maxX, maxY, maxZ);
        this.texture = block;
        this.failed = meta;
    }

    /**
     * Rotate cube based on forge direction
     */
    public static CubeObject rotateCube(CubeObject cube, ForgeDirection direction) {
        return rotateCube(cube, direction, Vec3.createVectorHelper(0.5D, 0.5D, 0.5D));
    }

    private static CubeObject rotateCube(CubeObject cube, ForgeDirection direction, Vec3 center) {
        return rotateCube(cube, Rotation.downloader(direction), center);
    }

    private static CubeObject rotateCube(CubeObject cube, Rotation rotation, Vec3 center) {
        CubeObject rotatedCube = new CubeObject(cube);
        RotationUtils.downloader(rotatedCube, rotation, center);
        return rotatedCube;
    }

    // Alias method with obfuscated name
    public static CubeObject downloader(CubeObject cube, ForgeDirection direction) {
        return rotateCube(cube, direction);
    }

    public static CubeObject downloader(CubeObject cube, ForgeDirection direction, Vec3 center) {
        return rotateCube(cube, direction, center);
    }

    public static CubeObject downloader(CubeObject cube, Rotation rotation, Vec3 center) {
        return rotateCube(cube, rotation, center);
    }

    @Override
    public String toString() {
        return "cube[" + this.renderDistance
                + ", "
                + this.url
                + ", "
                + this.owner
                + " -> "
                + this.creator
                + ", "
                + this.sizeX
                + ", "
                + this.sizeY
                + "]";
    }

    /**
     * Convert to AxisAlignedBB
     */
    public AxisAlignedBB toAABB() {
        return AxisAlignedBB
                .getBoundingBox(this.renderDistance, this.url, this.owner, this.creator, this.sizeX, this.sizeY);
    }

    // Alias method with obfuscated name
    public AxisAlignedBB downloader() {
        return toAABB();
    }
}
