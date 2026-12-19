package br.voxassist.core;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Salva e carrega as preferências em um arquivo .properties LOCAL.
 * Nada é enviado pela rede. O arquivo guarda apenas preferências visuais,
 * nenhum texto digitado e nenhum dado pessoal.
 */
public final class SettingsStore {

    private final Path file;

    public SettingsStore(Path file) { this.file = file; }

    /** Pasta do usuário: ~/.voxassist/settings.properties */
    public static Path defaultPath() {
        return Path.of(System.getProperty("user.home"), ".voxassist", "settings.properties");
    }

    public Path file() { return file; }

    /** Carrega as preferências; se o arquivo não existir ou estiver corrompido, usa os padrões. */
    public Settings load() {
        Settings s = new Settings();
        if (!Files.isRegularFile(file)) return s;

        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(file)) {
            p.load(in);
        } catch (IOException | IllegalArgumentException e) {
            return new Settings();
        }

        try {
            s.setTheme(Settings.Theme.valueOf(p.getProperty("theme", "DARK")));
        } catch (IllegalArgumentException ignored) { /* mantém o padrão */ }
        s.setFontSize(intOf(p, "fontSize", s.getFontSize()));
        s.setKeySize(intOf(p, "keySize", s.getKeySize()));
        s.setAccentColor(p.getProperty("accentColor"));
        s.setDwellEnabled(Boolean.parseBoolean(p.getProperty("dwellEnabled", "false")));
        s.setDwellMillis(intOf(p, "dwellMillis", s.getDwellMillis()));
        s.setAnimations(Boolean.parseBoolean(p.getProperty("animations", "true")));
        return s;
    }

    public void save(Settings s) throws IOException {
        Properties p = new Properties();
        p.setProperty("theme", s.getTheme().name());
        p.setProperty("fontSize", Integer.toString(s.getFontSize()));
        p.setProperty("keySize", Integer.toString(s.getKeySize()));
        p.setProperty("accentColor", s.getAccentColor());
        p.setProperty("dwellEnabled", Boolean.toString(s.isDwellEnabled()));
        p.setProperty("dwellMillis", Integer.toString(s.getDwellMillis()));
        p.setProperty("animations", Boolean.toString(s.isAnimations()));

        Path parent = file.getParent();
        if (parent != null) Files.createDirectories(parent);
        try (OutputStream out = Files.newOutputStream(file)) {
            p.store(out, "VoxAssist AI - preferencias locais");
        }
    }

    /** Apaga o arquivo de preferências (direito do usuário de excluir seus dados). */
    public void delete() throws IOException {
        Files.deleteIfExists(file);
    }

    private static int intOf(Properties p, String key, int def) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(def)).trim());
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
