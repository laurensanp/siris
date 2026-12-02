package com.siris;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PlatformTest {

    @Test
    void osNamesAreRecognised() {
        assertEquals(Platform.Os.WINDOWS, Platform.Os.of("Windows 11"));
        assertEquals(Platform.Os.LINUX, Platform.Os.of("Linux"));
        assertEquals(Platform.Os.OTHER, Platform.Os.of("Mac OS X"));
        assertEquals(Platform.Os.OTHER, Platform.Os.of(null));
    }

    @Test
    void windowsKeepsItsFiles() {
        assertEquals(List.of("siris.dll", "nvngx_dlss.dll", "nvngx_dlssg.dll", "NVIDIA_DLSS_LICENSE.txt"),
            Platform.nativeFiles(Platform.Os.WINDOWS));
        assertEquals("siris.dll", Platform.bridgeFile(Platform.Os.WINDOWS));
    }

    @Test
    void linuxFiles() {
        List<String> files = Platform.nativeFiles(Platform.Os.LINUX);
        assertEquals("libsiris.so", Platform.bridgeFile(Platform.Os.LINUX));
        assertTrue(files.contains("libsiris.so"));
        assertTrue(files.contains(Platform.DLSS_LINUX_SO));
        assertTrue(files.contains("NVIDIA_DLSS_LICENSE.txt"));
        assertFalse(files.stream().anyMatch(name -> name.endsWith(".dll")));
    }

    @Test
    void otherSystemsHaveNoNatives() {
        assertTrue(Platform.nativeFiles(Platform.Os.OTHER).isEmpty());
        assertEquals(null, Platform.bridgeFile(Platform.Os.OTHER));
    }

    @Test
    void presenterOnlyOnWindows() {
        assertTrue(Platform.presenterSupported(Platform.Os.WINDOWS));
        assertFalse(Platform.presenterSupported(Platform.Os.LINUX));
        assertFalse(Platform.presenterSupported(Platform.Os.OTHER));
    }
}
