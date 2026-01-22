package com.creativemd.opf;

import org.lwjgl.opengl.GL11;

/**
 * Base class for all picture textures (static, animated, video)
 */
public abstract class PictureTexture {

    public int texture; // Obfuscated name, original: width
    public int downloader; // Obfuscated name, original: height

    public PictureTexture(int width, int height) {
        this.texture = width;
        this.downloader = height;
    }

    /**
     * Called every tick to update the texture (for animations/video)
     */
    public abstract void tick();

    /**
     * Get the OpenGL texture ID for current frame
     * 
     * @return texture ID or -1 if not loaded
     */
    public abstract int getTextureId();

    /**
     * Check if texture is loaded and ready
     */
    public boolean isLoaded() {
        return this.getTextureId() != -1;
    }

    /**
     * Delete the OpenGL texture
     */
    public void delete() {
        GL11.glDeleteTextures(this.getTextureId());
    }

    /**
     * Cleanup resources (override if needed)
     */
    public void cleanup() {}

    /**
     * Get width (deobfuscated name for texture field)
     */
    public int getWidth() {
        return this.texture;
    }

    /**
     * Get height (deobfuscated name for downloader field)
     */
    public int getHeight() {
        return this.downloader;
    }

    /**
     * Bind texture for rendering (alias for GL bind + getTextureId)
     */
    public void url() {
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.getTextureId());
    }

    /**
     * Alias method for obfuscated code compatibility
     */
    public int texture() {
        return this.getTextureId();
    }
}
