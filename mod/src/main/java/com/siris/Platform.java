package com.siris;

import java.util.List;
import java.util.Locale;

/** Which natives the running OS needs, and what the bridge can do there. */
public final class Platform {

    /** DLSS Super Resolution runtime shipped for Linux (DLSS SDK v310.9.16). */
    public static final String DLSS_LINUX_SO = "libnvidia-ngx-dlss.so.310.9.16";

    public enum Os {
        WINDOWS, LINUX, OTHER;

        static Os of(String osName) {
            String name = osName == null ? "" : osName.toLowerCase(Locale.ROOT);
            if (name.startsWith("windows")) {
                return WINDOWS;
            }
            return name.startsWith("linux") ? LINUX : OTHER;
        }
    }

    private static final Os CURRENT = Os.of(System.getProperty("os.name"));

    private Platform() {
    }

    public static Os current() {
        return CURRENT;
    }

    public static boolean isLinux() {
        return CURRENT == Os.LINUX;
    }

    /** The bridge library, loaded with System.load; null where there is none. */
    public static String bridgeFile(Os os) {
        return switch (os) {
            case WINDOWS -> "siris.dll";
            case LINUX -> "libsiris.so";
            case OTHER -> null;
        };
    }

    /** Every file extracted from the jar's /natives/ into the game's siris folder. */
    public static List<String> nativeFiles(Os os) {
        return switch (os) {
            case WINDOWS -> List.of("siris.dll", "nvngx_dlss.dll", "nvngx_dlssg.dll", "NVIDIA_DLSS_LICENSE.txt");
            case LINUX -> List.of("libsiris.so", DLSS_LINUX_SO, "NVIDIA_DLSS_LICENSE.txt");
            case OTHER -> List.of();
        };
    }

    public static List<String> nativeFiles() {
        return nativeFiles(CURRENT);
    }

    public static String bridgeFile() {
        return bridgeFile(CURRENT);
    }

    /** The DLSS presenter (own swapchain, Frame Generation) exists only in the Windows bridge. */
    public static boolean presenterSupported(Os os) {
        return os == Os.WINDOWS;
    }

    public static boolean presenterSupported() {
        return presenterSupported(CURRENT);
    }
}
