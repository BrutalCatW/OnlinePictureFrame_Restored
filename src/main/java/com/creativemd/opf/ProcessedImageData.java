package com.creativemd.opf;

import java.awt.Dimension;
import java.awt.image.BufferedImage;
import java.nio.ByteBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/**
 * Processed image data ready for OpenGL texture upload Supports both static images and animated GIFs with multiple
 * frames
 */
public class ProcessedImageData {

    private final int width;
    private final int height;
    private final FrameData[] frames;
    private final long[] frameTimestamps;
    private final long totalDuration;

    /**
     * Create from static BufferedImage
     */
    public ProcessedImageData(BufferedImage image) {
        this.width = image.getWidth();
        this.height = image.getHeight();
        this.frames = new FrameData[] { processImage(image) };
        this.frameTimestamps = new long[] { 0L };
        this.totalDuration = 0L;
    }

    /**
     * Create from animated GIF decoder
     */
    public ProcessedImageData(GifDecoder decoder) {
        Dimension frameSize = decoder.getFrameSize();
        this.width = (int) frameSize.getWidth();
        this.height = (int) frameSize.getHeight();
        this.frames = new FrameData[decoder.getFrameCount()];
        this.frameTimestamps = new long[decoder.getFrameCount()];

        long time = 0L;
        for (int i = 0; i < decoder.getFrameCount(); i++) {
            this.frames[i] = processImage(decoder.getFrame(i));
            this.frameTimestamps[i] = time;
            time += decoder.getDelay(i);
        }

        this.totalDuration = time;
    }

    /**
     * Upload frame data to OpenGL texture
     * 
     * @param buffer   Pixel data buffer
     * @param hasAlpha Whether image has alpha channel
     * @param width    Image width
     * @param height   Image height
     * @return OpenGL texture ID
     */
    private static int uploadToTexture(ByteBuffer buffer, boolean hasAlpha, int width, int height) {
        int textureID = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureID);

        // Texture parameters
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);

        if (!hasAlpha) {
            GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);
        }

        // Upload texture data
        GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                hasAlpha ? GL11.GL_RGBA8 : GL11.GL_RGB8,
                width,
                height,
                0,
                hasAlpha ? GL11.GL_RGBA : GL11.GL_RGB,
                GL11.GL_UNSIGNED_BYTE,
                buffer);

        return textureID;
    }

    /**
     * Process BufferedImage into FrameData
     * 
     * @param image Source image
     * @return Processed frame data with pixel buffer
     */
    private static FrameData processImage(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        int[] pixels = new int[width * height];
        image.getRGB(0, 0, width, height, pixels, 0, width);

        // Check if image actually uses alpha channel
        boolean hasAlpha = false;
        if (image.getColorModel().hasAlpha()) {
            for (int pixel : pixels) {
                if (((pixel >> 24) & 0xFF) < 255) {
                    hasAlpha = true;
                    break;
                }
            }
        }

        // Convert to byte buffer (RGB or RGBA)
        int bytesPerPixel = hasAlpha ? 4 : 3;
        ByteBuffer byteBuffer = BufferUtils.createByteBuffer(width * height * bytesPerPixel);

        for (int pixel : pixels) {
            byteBuffer.put((byte) ((pixel >> 16) & 0xFF)); // R
            byteBuffer.put((byte) ((pixel >> 8) & 0xFF)); // G
            byteBuffer.put((byte) (pixel & 0xFF)); // B
            if (hasAlpha) {
                byteBuffer.put((byte) ((pixel >> 24) & 0xFF)); // A
            }
        }

        byteBuffer.flip();
        return new FrameData(byteBuffer, hasAlpha);
    }

    /**
     * Get image width
     */
    public int getWidth() {
        return this.width;
    }

    /**
     * Get image height
     */
    public int getHeight() {
        return this.height;
    }

    /**
     * Get frame timestamps (for animation)
     */
    public long[] getFrameTimestamps() {
        return this.frameTimestamps;
    }

    /**
     * Get total animation duration in milliseconds
     */
    public long getTotalDuration() {
        return this.totalDuration;
    }

    /**
     * Check if this is an animated image (multiple frames)
     */
    public boolean isAnimated() {
        return this.frames.length > 1;
    }

    /**
     * Get number of frames
     */
    public int getFrameCount() {
        return this.frames.length;
    }

    /**
     * Upload frame to OpenGL texture and return texture ID Note: Frame data is freed after upload (set to null)
     * 
     * @param index Frame index
     * @return OpenGL texture ID or -1 if invalid
     */
    public int uploadFrame(int index) {
        if (index >= 0 && index < this.frames.length) {
            FrameData frame = this.frames[index];
            if (frame != null) {
                this.frames[index] = null; // Free memory after upload
                return uploadToTexture(frame.buffer, frame.hasAlpha, this.width, this.height);
            }
        }
        return -1;
    }

    /**
     * Internal frame data holder
     */
    private static class FrameData {

        private final ByteBuffer buffer;
        private final boolean hasAlpha;

        public FrameData(ByteBuffer buffer, boolean hasAlpha) {
            this.buffer = buffer;
            this.hasAlpha = hasAlpha;
        }
    }
}
