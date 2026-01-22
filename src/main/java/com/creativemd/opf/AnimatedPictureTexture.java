package com.creativemd.opf;

import java.util.Arrays;

/**
 * Animated GIF texture with multiple frames Frames are lazily loaded during tick() to avoid lag spikes
 */
public class AnimatedPictureTexture extends PictureTexture {

    private final int[] textureIds;
    private final long[] frameTimestamps;
    private final long totalDuration;
    private int loadedFrames;
    private ProcessedImageData imageData;

    /**
     * Create from processed GIF image data
     * 
     * @param image Processed GIF with multiple frames
     */
    public AnimatedPictureTexture(ProcessedImageData image) {
        super(image.getWidth(), image.getHeight());
        this.imageData = image;
        this.textureIds = new int[image.getFrameCount()];
        this.frameTimestamps = image.getFrameTimestamps();
        this.totalDuration = image.getTotalDuration();
        Arrays.fill(this.textureIds, -1);
    }

    /**
     * Lazy-load frames gradually to avoid lag Loads frames for up to 10ms per tick
     */
    @Override
    public void tick() {
        if (this.imageData != null) {
            long startTime = System.currentTimeMillis();
            int index = 0;

            // Load frames for up to 10ms
            while (this.loadedFrames < this.textureIds.length && index < this.textureIds.length
                    && System.currentTimeMillis() - startTime < 10L) {

                // Find next unloaded frame
                while (this.textureIds[index] != -1 && index < this.textureIds.length - 1) {
                    index++;
                }

                // Upload frame
                if (this.textureIds[index] == -1) {
                    this.textureIds[index] = uploadFrame(index);
                }
            }
        }
    }

    /**
     * Get current frame texture ID based on animation time
     * 
     * @return OpenGL texture ID for current frame
     */
    @Override
    public int getTextureId() {
        // Calculate current time in animation loop
        long time = this.totalDuration > 0L ? System.currentTimeMillis() % this.totalDuration : 0L;

        // Find frame index for current time
        int index = 0;
        for (int i = 0; i < this.frameTimestamps.length; i++) {
            if (this.frameTimestamps[i] <= time) {
                index = i;
            } else {
                break;
            }
        }

        return this.textureIds[index];
    }

    /**
     * Upload single frame to OpenGL
     * 
     * @param index Frame index
     * @return OpenGL texture ID
     */
    private int uploadFrame(int index) {
        int id = this.imageData.uploadFrame(index);
        this.textureIds[index] = id;

        // Free image data once all frames are loaded
        if (++this.loadedFrames >= this.imageData.getFrameCount()) {
            this.imageData = null;
        }

        return id;
    }
}
