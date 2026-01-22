package com.creativemd.opf;

import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

public class RotationUtils {

    public static Vec3 downloader(Vec3 vector, ForgeDirection direction) {
        return downloader(vector, Rotation.downloader(direction));
    }

    private static Vec3 downloader(Vec3 vector, Rotation direction) {
        double tempX = vector.xCoord;
        double tempY = vector.yCoord;
        double tempZ = vector.zCoord;
        switch (direction) {
            case failed:
                vector.xCoord = -tempY;
                break;
            case url:
                vector.yCoord = -tempX;
                break;
            case renderDistance:
                vector.zCoord = -tempY;
                vector.yCoord = tempZ;
                break;
            case owner:
                vector.zCoord = tempY;
                vector.yCoord = -tempZ;
                break;
            case creator:
                vector.xCoord = -tempZ;
                vector.zCoord = tempX;
                break;
            case sizeX:
                vector.xCoord = tempZ;
                vector.zCoord = -tempX;
                break;
            case texture:
                vector.xCoord = -tempX;
                vector.zCoord = -tempZ;
        }

        return vector;
    }

    static void downloader(CubeObject cube, Rotation direction, Vec3 center) {
        double minX = cube.renderDistance;
        double minY = cube.url;
        double minZ = cube.owner;
        double maxX = cube.creator;
        double maxY = cube.sizeX;
        double maxZ = cube.sizeY;
        if (center != null) {
            minX -= center.xCoord;
            minY -= center.yCoord;
            minZ -= center.zCoord;
            maxX -= center.xCoord;
            maxY -= center.yCoord;
            maxZ -= center.zCoord;
        }

        Vec3 min = downloader(Vec3.createVectorHelper(minX, minY, minZ), direction);
        Vec3 max = downloader(Vec3.createVectorHelper(maxX, maxY, maxZ), direction);
        if (center != null) {
            min = min.addVector(center.xCoord, center.yCoord, center.zCoord);
            max = max.addVector(center.xCoord, center.yCoord, center.zCoord);
        }

        if (min.xCoord < max.xCoord) {
            cube.renderDistance = min.xCoord;
            cube.creator = max.xCoord;
        } else {
            cube.renderDistance = max.xCoord;
            cube.creator = min.xCoord;
        }

        if (min.yCoord < max.yCoord) {
            cube.url = min.yCoord;
            cube.sizeX = max.yCoord;
        } else {
            cube.url = max.yCoord;
            cube.sizeX = min.yCoord;
        }

        if (min.zCoord < max.zCoord) {
            cube.owner = min.zCoord;
            cube.sizeY = max.zCoord;
        } else {
            cube.owner = max.zCoord;
            cube.sizeY = min.zCoord;
        }

    }
}
