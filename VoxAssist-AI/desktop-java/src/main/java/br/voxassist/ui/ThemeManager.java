package br.voxassist.ui;

import br.voxassist.core.Settings;
import javafx.scene.Parent;

/**
 * Aplica tema, cor de destaque e tamanho de fonte na raiz da cena.
 * O CSS (app.css) define as cores de cada tema; aqui só escolhemos a classe do tema
 * e injetamos duas variáveis: -vx-accent e -fx-font-size.
 */
public final class ThemeManager {
    private ThemeManager() { }

    private static final String HIGH_CONTRAST_ACCENT = "#FFD400";

    public static void apply(Parent root, Settings s) {
        root.getStyleClass().removeAll("theme-dark", "theme-light", "theme-contrast");
        root.getStyleClass().add(switch (s.getTheme()) {
            case DARK -> "theme-dark";
            case LIGHT -> "theme-light";
            case HIGH_CONTRAST -> "theme-contrast";
        });
        String accent = s.getTheme() == Settings.Theme.HIGH_CONTRAST
                ? HIGH_CONTRAST_ACCENT : s.getAccentColor();
        root.setStyle("-vx-accent: " + accent + "; -fx-font-size: " + s.getFontSize() + "px;");
    }
}
