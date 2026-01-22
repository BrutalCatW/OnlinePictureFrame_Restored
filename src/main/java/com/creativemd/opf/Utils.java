package com.creativemd.opf;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.CookieStore;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.entity.player.EntityPlayer;

/**
 * Utility methods for file type detection and permission checking
 */
public class Utils {

    // Debug mode flag
    public static boolean debugMode = false;

    // Supported file extensions
    static List<String> VIDEO_EXTENSIONS = Arrays.asList("mp4", "avi", "mkv");
    static List<String> STATIC_IMAGE_EXTENSIONS = Arrays.asList("jpg", "png", "jpeg", "ico");
    static List<String> GIF_EXTENSIONS = Collections.singletonList("gif");
    static List<String> ALL_SUPPORTED_EXTENSIONS = Arrays
            .asList("mp4", "avi", "mkv", "jpg", "png", "jpeg", "ico", "gif");

    /**
     * Check if URL is a video file
     */
    public static boolean isVideoFile(String inputURL) {
        Pattern pattern = Pattern.compile("(?i)(mp4|avi|mkv)");
        Matcher matcher = pattern.matcher(inputURL);
        if (matcher.find()) {
            if (isDebugMode()) {
                System.out.println(
                        "[OPFrame] File extension: " + matcher.group()
                                + ". Is video? "
                                + VIDEO_EXTENSIONS.contains(matcher.group()));
            }
            return VIDEO_EXTENSIONS.contains(matcher.group());
        } else {
            return false;
        }
    }

    /**
     * Check if URL is a supported file type
     */
    public static boolean isSupportedFileType(String inputURL) {
        Pattern pattern = Pattern.compile("(?i)(mp4|avi|mkv|jpg|png|jpeg|ico|gif)");
        Matcher matcher = pattern.matcher(inputURL);
        if (matcher.find()) {
            if (isDebugMode()) {
                System.out.println(
                        "[OPFrame] File extension: " + matcher.group()
                                + ". Supported? "
                                + ALL_SUPPORTED_EXTENSIONS.contains(matcher.group()));
            }
            return ALL_SUPPORTED_EXTENSIONS.contains(matcher.group());
        } else {
            return false;
        }
    }

    /**
     * Check if URL is a GIF file
     */
    public static boolean isGifFile(String inputURL) {
        Pattern pattern = Pattern.compile("(?i)(gif)");
        Matcher matcher = pattern.matcher(inputURL);
        if (matcher.find()) {
            if (isDebugMode()) {
                System.out.println(
                        "[OPFrame] File extension: " + matcher.group()
                                + ". Is GIF? "
                                + GIF_EXTENSIONS.contains(matcher.group()));
            }
            return GIF_EXTENSIONS.contains(matcher.group());
        } else {
            return false;
        }
    }

    /**
     * Check if URL is a static image file (not animated)
     */
    public static boolean isStaticImageFile(String inputURL) {
        Pattern pattern = Pattern.compile("(?i)(jpg|png|jpeg|ico)");
        Matcher matcher = pattern.matcher(inputURL);
        if (matcher.find()) {
            if (isDebugMode()) {
                System.out.println(
                        "[OPFrame] File extension: " + matcher.group()
                                + ". Is static image? "
                                + STATIC_IMAGE_EXTENSIONS.contains(matcher.group()));
            }
            return STATIC_IMAGE_EXTENSIONS.contains(matcher.group());
        } else {
            return false;
        }
    }

    /**
     * Get HTTP response code for a URL
     */
    public static int getHttpResponseCode(String urlToRead) {
        int responseCode = 0;
        CookieHandler.setDefault(new CookieManager((CookieStore) null, CookiePolicy.ACCEPT_ALL));

        try {
            URL url = new URL(urlToRead);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.addRequestProperty(
                    "User-Agent",
                    "Mozilla/5.0 (Windows NT 6.1; WOW64; rv:25.0) Gecko/20100101 Firefox/25.0");
            connection.setInstanceFollowRedirects(false);
            responseCode = connection.getResponseCode();
            connection.disconnect();
        } catch (Exception e) {
            e.printStackTrace();
        }

        return responseCode;
    }

    /**
     * Check if player has admin permissions (bypass size limits, etc.)
     */
    public static boolean hasAdminPermission(EntityPlayer player) {
        // Admin permissions require either EventHelper permission OR creative mode
        return EventUtils.impl.hasPermission(player, "opframe.admin") || player.capabilities.isCreativeMode;
    }

    /**
     * Check if player can use picture frames (basic usage)
     */
    public static boolean hasUsePermission(EntityPlayer player) {
        return EventUtils.impl.hasPermission(player, "opframe.use");
    }

    // Alias for obfuscated code compatibility
    public static boolean texture(EntityPlayer player) {
        return hasUsePermission(player);
    }

    /**
     * Check if player can use commands
     */
    public static boolean hasCommandPermission(EntityPlayer player) {
        return EventUtils.impl.hasPermission(player, "opframe.command");
    }

    // Alias for obfuscated code compatibility
    public static boolean failed(EntityPlayer player) {
        return hasCommandPermission(player);
    }

    /**
     * Check if player can edit pictures (change URL, settings)
     */
    public static boolean hasEditPermission(EntityPlayer player) {
        return EventUtils.impl.hasPermission(player, "opframe.edit");
    }

    // Alias for obfuscated code compatibility (used to check if can change URL)
    public static boolean renderDistance(EntityPlayer player) {
        return hasEditPermission(player);
    }

    // Alias for obfuscated code compatibility (used for admin size overrides)
    public static boolean downloader(EntityPlayer player) {
        return hasAdminPermission(player);
    }

    // Alias for obfuscated code compatibility
    public static int url(String urlToCheck) {
        return getHttpResponseCode(urlToCheck);
    }

    /**
     * Check if debug mode is enabled
     */
    public static boolean isDebugMode() {
        return debugMode || (OPFrame.CONFIG != null && OPFrame.CONFIG.enableDebugLogging);
    }
}
