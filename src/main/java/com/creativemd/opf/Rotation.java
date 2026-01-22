package com.creativemd.opf;

import net.minecraftforge.common.util.ForgeDirection;

public enum Rotation {

    downloader,
    texture,
    failed,
    renderDistance,
    url,
    owner,
    creator,
    sizeX,
    sizeY;

    public static Rotation downloader(ForgeDirection direction) {
        switch (direction) {
            case DOWN:
                return url;
            case EAST:
                return downloader;
            case NORTH:
                return sizeX;
            case SOUTH:
                return creator;
            case UP:
                return failed;
            case WEST:
                return texture;
            default:
                return sizeY;
        }
    }
}
