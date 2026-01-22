package com.creativemd.opf;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.renderer.texture.TextureUtil;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.sun.jna.Memory;

import uk.co.caprica.vlcj.component.DirectMediaPlayerComponent;
import uk.co.caprica.vlcj.player.direct.BufferFormat;
import uk.co.caprica.vlcj.player.direct.BufferFormatCallback;
import uk.co.caprica.vlcj.player.direct.DirectMediaPlayer;
import uk.co.caprica.vlcj.player.direct.RenderCallback;
import uk.co.caprica.vlcj.player.direct.format.RV32BufferFormat;

/**
 * Video texture using VLC media player via vlcj library Supports mp4, avi, mkv and other video formats supported by VLC
 */
public class VideoTexture extends PictureTexture {

    // Static list to track all active video textures for cleanup on world unload
    private static final List<VideoTexture> activeVideos = new ArrayList<VideoTexture>();

    private final String url;
    private DirectMediaPlayerComponent mediaPlayerComponent;
    private DirectMediaPlayer mediaPlayer;

    private int textureId = -1;
    private Memory frameMemory;
    private ByteBuffer frameBuffer;
    private boolean frameReady = false;
    private long lastFrameTime = 0; // Track when last frame was received

    private int videoWidth = 640;
    private int videoHeight = 480;

    private boolean initialized = false;
    private boolean failed = false;

    // 3D positional audio
    private double frameX, frameY, frameZ; // Frame position in world
    private int currentVolume = -1; // Track current VLC volume to avoid unnecessary updates

    /**
     * Create video texture from URL
     *
     * @param url Video URL (local file or remote stream)
     */
    public VideoTexture(String url) {
        super(640, 480);
        this.url = url;

        if (Utils.isDebugMode()) {
            System.out.println("[OPFrame] Creating VideoTexture for: " + url);
        }

        try {
            // Check if we have a cached local file
            String mediaPath = getCachedFilePath(url);
            if (mediaPath != null) {
                if (Utils.isDebugMode()) {
                    System.out.println("[OPFrame] Using cached video file: " + mediaPath);
                }
                initializeVLC(mediaPath);
            } else {
                if (Utils.isDebugMode()) {
                    System.out.println("[OPFrame] Using remote video URL: " + url);
                }
                initializeVLC(url);
            }
        } catch (Exception e) {
            System.err.println("[OPFrame] Failed to initialize VLC for video: " + url);
            e.printStackTrace();
            failed = true;
        }

        // Add to active videos list for cleanup on world unload
        synchronized (activeVideos) {
            activeVideos.add(this);
        }
    }

    /**
     * Get path to cached video file if available
     */
    private String getCachedFilePath(String url) {
        try {
            TextureCache.CacheEntry entry = DownloadThread.textureCache.getEntry(url);
            if (entry != null) {
                java.io.File cacheFile = entry.getCacheFile();
                if (cacheFile.exists()) {
                    return cacheFile.getAbsolutePath();
                }
            }
        } catch (Exception e) {
            // Ignore cache errors
        }
        return null;
    }

    private void initializeVLC(String mediaPath) {
        // Set VLC library path BEFORE creating media player
        String vlcPath = VLCDiscovery.getVLCPath();
        if (vlcPath != null) {
            if (Utils.isDebugMode()) {
                System.out.println("[OPFrame] Setting VLC library path: " + vlcPath);
            }

            // Add VLC directory to JNA library search path
            com.sun.jna.NativeLibrary.addSearchPath("libvlc", vlcPath);
            com.sun.jna.NativeLibrary.addSearchPath("libvlccore", vlcPath);
        } else {
            throw new RuntimeException("VLC path not found - cannot initialize video player");
        }

        // Buffer format callback to get video dimensions
        BufferFormatCallback bufferFormatCallback = new BufferFormatCallback() {

            @Override
            public BufferFormat getBufferFormat(int sourceWidth, int sourceHeight) {
                videoWidth = sourceWidth;
                videoHeight = sourceHeight;

                if (Utils.isDebugMode()) {
                    System.out.println("[OPFrame] Video dimensions: " + videoWidth + "x" + videoHeight);
                }

                return new RV32BufferFormat(videoWidth, videoHeight);
            }
        };

        // Create media player component with custom render callback
        mediaPlayerComponent = new DirectMediaPlayerComponent(bufferFormatCallback) {

            @Override
            public RenderCallback onGetRenderCallback() {
                return new VideoRenderCallback();
            }
        };

        mediaPlayer = mediaPlayerComponent.getMediaPlayer();

        // Configure media player
        mediaPlayer.setRepeat(true); // Loop video

        // Audio: start with 0 volume, will be updated in tick() based on player distance
        if (OPFrame.CONFIG.enableVideoAudio) {
            mediaPlayer.setVolume(0); // Will be adjusted dynamically based on distance
        } else {
            mediaPlayer.setVolume(0); // Completely muted
        }

        // Start playing (mediaPath can be local file or URL)
        mediaPlayer.playMedia(mediaPath);

        initialized = true;

        if (Utils.isDebugMode()) {
            System.out.println("[OPFrame] VLC media player initialized for: " + mediaPath);
        }
    }

    /**
     * Render callback to receive video frames from VLC
     */
    private class VideoRenderCallback implements RenderCallback {

        @Override
        public void display(DirectMediaPlayer mediaPlayer, Memory[] nativeBuffers, BufferFormat bufferFormat) {
            if (nativeBuffers != null && nativeBuffers.length > 0 && nativeBuffers[0] != null) {
                // Only mark ready if frame actually changed (different timestamp)
                long currentTime = System.currentTimeMillis();
                if (currentTime - lastFrameTime >= 16) { // ~60 FPS max (16ms between frames)
                    frameMemory = nativeBuffers[0];
                    frameBuffer = frameMemory.getByteBuffer(0, frameMemory.size());
                    frameReady = true;
                    lastFrameTime = currentTime;
                }
            }
        }
    }

    @Override
    public void tick() {
        if (failed || !initialized) {
            return;
        }

        // Update 3D positional audio
        updateAudio();

        // Check if we have a new frame to upload
        if (frameReady && frameBuffer != null) {
            uploadFrameToTexture();
            frameReady = false;
        }
    }

    /**
     * Set frame position for 3D audio calculations
     */
    public void setFramePosition(double x, double y, double z) {
        this.frameX = x;
        this.frameY = y;
        this.frameZ = z;
    }

    /**
     * Update audio volume based on player distance (3D positional audio)
     */
    private void updateAudio() {
        if (mediaPlayer == null || !OPFrame.CONFIG.enableVideoAudio) {
            return;
        }

        try {
            // Get client player
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getMinecraft();
            if (mc == null || mc.thePlayer == null) {
                return;
            }

            net.minecraft.entity.player.EntityPlayer player = mc.thePlayer;

            // Calculate distance from player to frame
            double dx = player.posX - (frameX + 0.5);
            double dy = player.posY - (frameY + 0.5);
            double dz = player.posZ - (frameZ + 0.5);
            double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);

            int maxDistance = OPFrame.CONFIG.videoAudioDistance;
            int targetVolume;

            if (distance >= maxDistance) {
                // Too far - no sound
                targetVolume = 0;
            } else {
                // Calculate volume based on distance (linear falloff)
                // 0 blocks = 100% volume
                // maxDistance blocks = 0% volume
                double volumeFactor = 1.0 - (distance / maxDistance);

                // Apply Minecraft client sound settings (MASTER + RECORDS category)
                // Using obfuscated method names for 1.7.10
                float masterVolume = mc.gameSettings.getSoundLevel(net.minecraft.client.audio.SoundCategory.MASTER);
                float recordsVolume = mc.gameSettings.getSoundLevel(net.minecraft.client.audio.SoundCategory.RECORDS);
                targetVolume = (int) (volumeFactor * masterVolume * recordsVolume * 100.0);

                // Clamp to 0-100 range
                targetVolume = Math.max(0, Math.min(100, targetVolume));
            }

            // Only update if volume changed (avoid unnecessary VLC calls)
            if (targetVolume != currentVolume) {
                mediaPlayer.setVolume(targetVolume);
                currentVolume = targetVolume;

                if (Utils.isDebugMode() && targetVolume > 0) {
                    System.out.println(
                            String.format(
                                    "[OPFrame] Updated video audio: distance=%.1f blocks, volume=%d%%",
                                    distance,
                                    targetVolume));
                }
            }
        } catch (Exception e) {
            // Ignore audio update errors
        }
    }

    private void uploadFrameToTexture() {
        // Create OpenGL texture on first frame
        if (textureId == -1) {
            textureId = TextureUtil.glGenTextures();

            if (Utils.isDebugMode()) {
                System.out.println("[OPFrame] Created OpenGL texture ID: " + textureId + " for video");
            }
        }

        // Bind and upload frame to texture
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, textureId);

        // Set texture parameters
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);

        // Upload RGBA frame data
        // RV32BufferFormat provides BGRA format
        frameBuffer.rewind();
        GL11.glTexImage2D(
                GL11.GL_TEXTURE_2D,
                0,
                GL11.GL_RGBA,
                videoWidth,
                videoHeight,
                0,
                GL12.GL_BGRA, // vlcj provides BGRA format (GL12 extension)
                GL11.GL_UNSIGNED_BYTE,
                frameBuffer);
    }

    @Override
    public int getTextureId() {
        return textureId;
    }

    @Override
    public void cleanup() {
        if (Utils.isDebugMode()) {
            System.out.println("[OPFrame] Cleaning up VideoTexture for: " + url);
        }

        // Remove from active videos list
        synchronized (activeVideos) {
            activeVideos.remove(this);
        }

        // Remove from cache FIRST to prevent reuse of dead texture
        DownloadThread.textureCache.removeFromCache(url);

        // Stop and release media player
        if (mediaPlayer != null) {
            try {
                mediaPlayer.stop();
                mediaPlayer.release();
            } catch (Exception e) {
                // Ignore errors during cleanup
            }
            mediaPlayer = null;
        }

        if (mediaPlayerComponent != null) {
            try {
                mediaPlayerComponent.release();
            } catch (Exception e) {
                // Ignore errors during cleanup
            }
            mediaPlayerComponent = null;
        }

        // Delete OpenGL texture
        if (textureId != -1) {
            TextureUtil.deleteTexture(textureId);
            textureId = -1;
        }

        frameBuffer = null;
        frameMemory = null;
        initialized = false;
        failed = true; // Mark as failed to prevent any further operations
    }

    /**
     * Stop and cleanup all active video textures Called when world is unloaded (disconnect, exit to menu, etc.)
     */
    public static void stopAllVideos() {
        System.out.println("[OPFrame] Stopping all active video textures");

        // Create copy to avoid concurrent modification
        List<VideoTexture> videosToStop;
        synchronized (activeVideos) {
            videosToStop = new ArrayList<VideoTexture>(activeVideos);
        }

        // Clean up all videos
        for (VideoTexture video : videosToStop) {
            try {
                video.cleanup();
            } catch (Exception e) {
                System.err.println("[OPFrame] Error cleaning up video: " + e.getMessage());
            }
        }

        System.out.println("[OPFrame] Stopped " + videosToStop.size() + " video texture(s)");
    }
}
