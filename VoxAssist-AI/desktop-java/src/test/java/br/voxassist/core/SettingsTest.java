package br.voxassist.core;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsTest {

    @Test
    void valuesAreClampedToValidRanges() {
        Settings s = new Settings();
        s.setFontSize(500);
        s.setKeySize(1);
        s.setDwellMillis(10);
        assertEquals(Settings.FONT_MAX, s.getFontSize());
        assertEquals(Settings.KEY_MIN, s.getKeySize());
        assertEquals(Settings.DWELL_MIN_MS, s.getDwellMillis());
    }

    @Test
    void invalidAccentColorIsIgnored() {
        Settings s = new Settings();
        s.setAccentColor("azul");
        assertEquals("#4F7CFF", s.getAccentColor());
        s.setAccentColor("#2eb67d");
        assertEquals("#2EB67D", s.getAccentColor());
    }

    @Test
    void saveAndLoadRoundTrip(@TempDir Path dir) throws Exception {
        SettingsStore store = new SettingsStore(dir.resolve("sub/settings.properties"));
        Settings s = new Settings();
        s.setTheme(Settings.Theme.HIGH_CONTRAST);
        s.setFontSize(26);
        s.setKeySize(90);
        s.setDwellEnabled(true);
        s.setDwellMillis(2000);
        s.setAnimations(false);
        store.save(s);

        Settings loaded = store.load();
        assertEquals(Settings.Theme.HIGH_CONTRAST, loaded.getTheme());
        assertEquals(26, loaded.getFontSize());
        assertEquals(90, loaded.getKeySize());
        assertTrue(loaded.isDwellEnabled());
        assertEquals(2000, loaded.getDwellMillis());
        assertFalse(loaded.isAnimations());
    }

    @Test
    void missingOrCorruptedFileGivesDefaults(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("settings.properties");
        SettingsStore store = new SettingsStore(file);
        assertEquals(Settings.Theme.DARK, store.load().getTheme());

        Files.writeString(file, "theme=XYZ\nfontSize=abc\n");
        Settings s = store.load();
        assertEquals(Settings.Theme.DARK, s.getTheme());
        assertEquals(18, s.getFontSize());
    }

    @Test
    void deleteRemovesFile(@TempDir Path dir) throws Exception {
        SettingsStore store = new SettingsStore(dir.resolve("settings.properties"));
        store.save(new Settings());
        assertTrue(Files.exists(store.file()));
        store.delete();
        assertFalse(Files.exists(store.file()));
    }

    @Test
    void resetRestoresDefaultsAndNotifiesListeners(@TempDir Path dir) {
        SettingsStore store = new SettingsStore(dir.resolve("settings.properties"));
        AppContext ctx = new AppContext(new Settings(), store);
        int[] calls = {0};
        ctx.addListener(() -> calls[0]++);

        ctx.update(s -> s.setFontSize(30));
        assertEquals(30, ctx.settings().getFontSize());
        assertTrue(Files.exists(store.file()));

        ctx.resetAndDeleteData();
        assertEquals(18, ctx.settings().getFontSize());
        assertFalse(Files.exists(store.file()));
        assertEquals(2, calls[0]);
    }
}
