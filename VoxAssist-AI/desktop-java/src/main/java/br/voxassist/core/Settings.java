package br.voxassist.core;

import java.util.regex.Pattern;

/**
 * Preferências de acessibilidade do usuário.
 * Classe simples (sem JavaFX) para poder ser testada e reutilizada por outros módulos.
 * Todos os setters validam os valores, então nunca existe uma configuração inválida.
 */
public final class Settings {

    public enum Theme { DARK, LIGHT, HIGH_CONTRAST }

    public static final int FONT_MIN = 14;
    public static final int FONT_MAX = 32;
    public static final int KEY_MIN = 48;
    public static final int KEY_MAX = 120;
    public static final int DWELL_MIN_MS = 300;
    public static final int DWELL_MAX_MS = 5000;

    private static final Pattern HEX_COLOR = Pattern.compile("^#[0-9A-Fa-f]{6}$");

    private Theme theme = Theme.DARK;
    private int fontSize = 18;
    private int keySize = 64;
    private String accentColor = "#4F7CFF";
    private boolean dwellEnabled = false;
    private int dwellMillis = 1500;
    private boolean animations = true;

    public Theme getTheme() { return theme; }
    public void setTheme(Theme theme) { if (theme != null) this.theme = theme; }

    public int getFontSize() { return fontSize; }
    public void setFontSize(int v) { this.fontSize = clamp(v, FONT_MIN, FONT_MAX); }

    public int getKeySize() { return keySize; }
    public void setKeySize(int v) { this.keySize = clamp(v, KEY_MIN, KEY_MAX); }

    public String getAccentColor() { return accentColor; }
    public void setAccentColor(String hex) {
        if (hex != null && HEX_COLOR.matcher(hex).matches()) this.accentColor = hex.toUpperCase();
    }

    public boolean isDwellEnabled() { return dwellEnabled; }
    public void setDwellEnabled(boolean v) { this.dwellEnabled = v; }

    public int getDwellMillis() { return dwellMillis; }
    public void setDwellMillis(int v) { this.dwellMillis = clamp(v, DWELL_MIN_MS, DWELL_MAX_MS); }

    public boolean isAnimations() { return animations; }
    public void setAnimations(boolean v) { this.animations = v; }

    /** Copia todos os valores de outra instância (mantém a mesma referência viva na interface). */
    public void copyFrom(Settings o) {
        setTheme(o.theme);
        setFontSize(o.fontSize);
        setKeySize(o.keySize);
        setAccentColor(o.accentColor);
        setDwellEnabled(o.dwellEnabled);
        setDwellMillis(o.dwellMillis);
        setAnimations(o.animations);
    }

    static int clamp(int v, int min, int max) { return Math.max(min, Math.min(max, v)); }
}
