package com.creativemd.opf;

/**
 * Static image texture (single frame, no animation)
 */
public class OrdinaryTexture extends PictureTexture {

    private final int textureId;

    /**
     * Create from processed image data
     * 
     * @param image Processed image with single frame
     */
    public OrdinaryTexture(ProcessedImageData image) {
        super(image.getWidth(), image.getHeight());
        this.textureId = image.uploadFrame(0);
    }

    @Override
    public void tick() {
        // Static image - no updates needed
    }

    @Override
    public int getTextureId() {
        return this.textureId;
    }
}
