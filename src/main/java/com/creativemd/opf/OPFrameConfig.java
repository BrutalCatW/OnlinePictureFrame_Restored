package com.creativemd.opf;

import java.io.File;

import net.minecraftforge.common.config.Configuration;

/**
 * Configuration for OnlinePictureFrame mod Provides HTTP proxy support and URL prefix functionality
 */
public class OPFrameConfig {

    // Network settings
    public String urlPrefix = "";
    public boolean useProxy = false;
    public String proxyHost = "";
    public int proxyPort = 8080;
    public String proxyUsername = "";
    public String proxyPassword = "";

    // Image settings
    public int maxActiveDownloads = 5;
    public int defaultRenderDistance = 512;

    // Feature toggles
    public boolean enableVLCSupport = true; // Enabled by default - VLC is commonly installed
    public boolean enableDebugLogging = false;

    // Video audio settings
    public boolean enableVideoAudio = true; // Enabled by default for 3D positional audio
    public int videoAudioDistance = 16;

    /**
     * Create config with default values
     */
    public OPFrameConfig() {}

    /**
     * Create and load config from file
     */
    public OPFrameConfig(File configFile) {
        load(configFile);
    }

    /**
     * Strip surrounding quotes from string (both single and double quotes)
     */
    private static String stripQuotes(String str) {
        if (str == null || str.length() < 2) {
            return str;
        }

        // Check if string is surrounded by quotes
        char first = str.charAt(0);
        char last = str.charAt(str.length() - 1);

        if ((first == '\'' && last == '\'') || (first == '"' && last == '"')) {
            return str.substring(1, str.length() - 1);
        }

        return str;
    }

    /**
     * Apply URL prefix to relative URLs Absolute URLs (starting with http:// or https://) are returned unchanged
     */
    public String applyUrlPrefix(String url) {
        if (url == null || url.isEmpty()) {
            return url;
        }

        // Don't modify absolute URLs
        if (url.toLowerCase().startsWith("http://") || url.toLowerCase().startsWith("https://")) {
            return url;
        }

        // Apply prefix to relative URLs
        if (urlPrefix != null && !urlPrefix.isEmpty()) {
            return urlPrefix + url;
        }

        return url;
    }

    /**
     * Load configuration from file
     */
    public void load(File configFile) {
        Configuration config = new Configuration(configFile);
        try {
            config.load();

            // Network settings
            urlPrefix = stripQuotes(
                    config.getString(
                            "urlPrefix",
                            Configuration.CATEGORY_GENERAL,
                            "",
                            "URL prefix to prepend to relative URLs (e.g., https://example.com/images/)"));
            useProxy = config.getBoolean(
                    "useProxy",
                    Configuration.CATEGORY_GENERAL,
                    false,
                    "Enable HTTP proxy for image downloads");
            proxyHost = stripQuotes(
                    config.getString(
                            "proxyHost",
                            Configuration.CATEGORY_GENERAL,
                            "",
                            "HTTP proxy hostname (e.g., proxy.example.com)"));
            proxyPort = config.getInt("proxyPort", Configuration.CATEGORY_GENERAL, 8080, 1, 65535, "HTTP proxy port");
            proxyUsername = stripQuotes(
                    config.getString(
                            "proxyUsername",
                            Configuration.CATEGORY_GENERAL,
                            "",
                            "HTTP proxy username (optional)"));
            proxyPassword = stripQuotes(
                    config.getString(
                            "proxyPassword",
                            Configuration.CATEGORY_GENERAL,
                            "",
                            "HTTP proxy password (optional)"));

            // Image settings
            maxActiveDownloads = config.getInt(
                    "maxActiveDownloads",
                    Configuration.CATEGORY_GENERAL,
                    5,
                    1,
                    20,
                    "Maximum number of simultaneous image downloads");
            defaultRenderDistance = config.getInt(
                    "defaultRenderDistance",
                    Configuration.CATEGORY_GENERAL,
                    512,
                    16,
                    1024,
                    "Default render distance for picture frames");

            // Feature toggles
            enableVLCSupport = config.getBoolean(
                    "enableVLCSupport",
                    Configuration.CATEGORY_GENERAL,
                    true, // Default: enabled
                    "Enable VLC media player support for video playback (requires VLC installed)");
            enableDebugLogging = config.getBoolean(
                    "enableDebugLogging",
                    Configuration.CATEGORY_GENERAL,
                    false,
                    "Enable debug logging to console");

            // Video audio settings
            enableVideoAudio = config.getBoolean(
                    "enableVideoAudio",
                    Configuration.CATEGORY_GENERAL,
                    true, // Default: enabled
                    "Enable 3D positional audio for videos (sound gets quieter with distance)");
            videoAudioDistance = config.getInt(
                    "videoAudioDistance",
                    Configuration.CATEGORY_GENERAL,
                    16,
                    1,
                    64,
                    "Maximum distance in blocks to hear video audio (0 blocks = full volume, max distance = silent)");

        } catch (Exception e) {
            System.err.println("[OPFrame] Error loading config: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }

    /**
     * Save configuration to file
     */
    public void save(File configFile) {
        Configuration config = new Configuration(configFile);
        try {
            config.load();

            config.get(Configuration.CATEGORY_GENERAL, "urlPrefix", "").set(urlPrefix);
            config.get(Configuration.CATEGORY_GENERAL, "useProxy", false).set(useProxy);
            config.get(Configuration.CATEGORY_GENERAL, "proxyHost", "").set(proxyHost);
            config.get(Configuration.CATEGORY_GENERAL, "proxyPort", 8080).set(proxyPort);
            config.get(Configuration.CATEGORY_GENERAL, "proxyUsername", "").set(proxyUsername);
            config.get(Configuration.CATEGORY_GENERAL, "proxyPassword", "").set(proxyPassword);
            config.get(Configuration.CATEGORY_GENERAL, "maxActiveDownloads", 5).set(maxActiveDownloads);
            config.get(Configuration.CATEGORY_GENERAL, "defaultRenderDistance", 512).set(defaultRenderDistance);
            config.get(Configuration.CATEGORY_GENERAL, "enableVLCSupport", true).set(enableVLCSupport);
            config.get(Configuration.CATEGORY_GENERAL, "enableDebugLogging", false).set(enableDebugLogging);
            config.get(Configuration.CATEGORY_GENERAL, "enableVideoAudio", true).set(enableVideoAudio);
            config.get(Configuration.CATEGORY_GENERAL, "videoAudioDistance", 16).set(videoAudioDistance);

        } catch (Exception e) {
            System.err.println("[OPFrame] Error saving config: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (config.hasChanged()) {
                config.save();
            }
        }
    }
}
