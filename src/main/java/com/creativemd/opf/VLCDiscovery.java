package com.creativemd.opf;

import java.io.File;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Utility class to detect VLC Media Player installation for video playback support
 */
@SideOnly(Side.CLIENT)
public class VLCDiscovery {

    private static Boolean vlcAvailable = null;
    private static String vlcPath = null;

    /**
     * Check if VLC is available on the system
     *
     * @return true if VLC is installed and accessible
     */
    public static boolean isVLCAvailable() {
        if (vlcAvailable != null) {
            return vlcAvailable;
        }

        // Check if VLC support is enabled in config
        if (!OPFrame.CONFIG.enableVLCSupport) {
            vlcAvailable = false;
            return false;
        }

        // Try to detect VLC installation
        vlcPath = detectVLC();
        vlcAvailable = vlcPath != null;

        if (OPFrame.CONFIG.enableDebugLogging) {
            if (vlcAvailable) {
                System.out.println("[OPFrame] VLC detected at: " + vlcPath);
            } else {
                System.out.println("[OPFrame] VLC not detected - video playback disabled");
            }
        }

        return vlcAvailable;
    }

    /**
     * Get VLC installation path (directory containing libvlc.dll/libvlc.so)
     *
     * @return path to VLC directory or null if not found
     */
    public static String getVLCPath() {
        if (vlcAvailable == null) {
            isVLCAvailable(); // Initialize detection
        }
        return vlcPath;
    }

    private static String detectVLC() {
        String os = System.getProperty("os.name").toLowerCase();

        if (os.contains("win")) {
            return detectVLCWindows();
        } else if (os.contains("mac")) {
            return detectVLCMac();
        } else if (os.contains("nix") || os.contains("nux")) {
            return detectVLCLinux();
        }

        return null;
    }

    private static String detectVLCWindows() {
        // Common VLC installation paths on Windows
        String programFiles = System.getenv("ProgramFiles");
        String programFilesX86 = System.getenv("ProgramFiles(x86)");

        String[] possibleDirs = { programFiles + "\\VideoLAN\\VLC", programFilesX86 + "\\VideoLAN\\VLC",
                "C:\\Program Files\\VideoLAN\\VLC", "C:\\Program Files (x86)\\VideoLAN\\VLC" };

        for (String dir : possibleDirs) {
            if (dir != null) {
                File vlcDir = new File(dir);
                File vlcExe = new File(vlcDir, "vlc.exe");
                File libvlc = new File(vlcDir, "libvlc.dll");
                File libvlccore = new File(vlcDir, "libvlccore.dll");

                if (vlcExe.exists() && libvlc.exists() && libvlccore.exists()) {
                    return vlcDir.getAbsolutePath();
                }
            }
        }

        return null;
    }

    private static String detectVLCMac() {
        // Common VLC installation path on macOS
        File vlcApp = new File("/Applications/VLC.app/Contents/MacOS/lib");
        if (vlcApp.exists()) {
            return vlcApp.getAbsolutePath();
        }
        return null;
    }

    private static String detectVLCLinux() {
        // Try common Linux library paths
        String[] possiblePaths = { "/usr/lib", "/usr/lib64", "/usr/lib/x86_64-linux-gnu", "/usr/local/lib" };

        for (String path : possiblePaths) {
            File libvlc = new File(path, "libvlc.so");
            if (libvlc.exists()) {
                return path;
            }
        }

        return null;
    }

    /**
     * Reset VLC detection cache (for testing)
     */
    public static void resetCache() {
        vlcAvailable = null;
    }
}
