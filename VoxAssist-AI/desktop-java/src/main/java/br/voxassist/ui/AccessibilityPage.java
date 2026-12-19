package br.voxassist.ui;

import br.voxassist.core.AppContext;
import br.voxassist.core.Settings;
import br.voxassist.core.Settings.Theme;
import javafx.animation.PauseTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.util.Duration;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Configurações de acessibilidade visual, de interação e de privacidade. */
public final class AccessibilityPage extends ScrollPane {

    private static final String[] PRESETS =
            {"#4F7CFF", "#2EB67D", "#E8912D", "#D6409F", "#8E5CF7", "#14B8C4"};
    private static final String WIPE_TEXT = "Apagar meus dados e restaurar padrões";

    private final AppContext ctx;
    private final Consumer<String> status;
    private boolean syncing = false;

    private final Map<Theme, ToggleButton> themeButtons = new EnumMap<>(Theme.class);
    private final Slider fontSlider;
    private final Slider keySlider;
    private final CheckBox dwellCheck = new CheckBox("Selecionar mantendo o ponteiro (ou o olhar) sobre o botão");
    private final Slider dwellSlider;
    private final CheckBox animCheck = new CheckBox("Animações discretas");
    private final ColorPicker picker = new ColorPicker();

    public AccessibilityPage(AppContext ctx, Consumer<String> status) {
        this.ctx = ctx;
        this.status = status;
        Settings s = ctx.settings();
        getStyleClass().add("vx-scroll");
        setFitToWidth(true);

        // ---- Aparência
        ToggleGroup group = new ToggleGroup();
        HBox themeRow = new HBox(10);
        for (Theme t : Theme.values()) {
            ToggleButton tb = new ToggleButton(switch (t) {
                case DARK -> "Escuro";
                case LIGHT -> "Claro";
                case HIGH_CONTRAST -> "Alto contraste";
            });
            tb.setToggleGroup(group);
            tb.getStyleClass().add("vx-seg");
            tb.setOnAction(e -> {
                if (!syncing) ctx.update(st -> st.setTheme(t));
                tb.setSelected(true);
            });
            themeButtons.put(t, tb);
            themeRow.getChildren().add(tb);
        }

        Label fontValue = new Label();
        fontSlider = slider(Settings.FONT_MIN, Settings.FONT_MAX, s.getFontSize(), 1, fontValue, " px",
                v -> ctx.update(st -> st.setFontSize(v)));
        Label keyValue = new Label();
        keySlider = slider(Settings.KEY_MIN, Settings.KEY_MAX, s.getKeySize(), 1, keyValue, " px",
                v -> ctx.update(st -> st.setKeySize(v)));

        HBox swatches = new HBox(10);
        swatches.setAlignment(Pos.CENTER_LEFT);
        for (String hex : PRESETS) {
            Button sw = new Button();
            sw.getStyleClass().add("vx-swatch");
            sw.setStyle("-fx-background-color: " + hex + ";");
            sw.setAccessibleText("Cor de destaque " + hex);
            sw.setOnAction(e -> ctx.update(st -> st.setAccentColor(hex)));
            swatches.getChildren().add(sw);
        }
        picker.setOnAction(e -> {
            if (!syncing) ctx.update(st -> st.setAccentColor(toHex(picker.getValue())));
        });
        swatches.getChildren().add(picker);
        ctx.addListener(() -> {
            boolean prev = syncing;
            syncing = true;
            try { picker.setValue(Color.web(ctx.settings().getAccentColor())); } finally { syncing = prev; }
        });

        Label contrastNote = muted("No alto contraste a cor de destaque é fixa (amarelo) para garantir a leitura.");

        VBox appearance = card("Aparência",
                row("Tema", themeRow),
                row("Tamanho da fonte", fontSlider, fontValue),
                row("Tamanho das teclas", keySlider, keyValue),
                row("Cor de destaque", swatches),
                contrastNote);

        // ---- Seleção
        Label dwellValue = new Label();
        dwellSlider = slider(Settings.DWELL_MIN_MS / 100, Settings.DWELL_MAX_MS / 100,
                s.getDwellMillis() / 100, 1, dwellValue, "", v -> ctx.update(st -> st.setDwellMillis(v * 100)));
        dwellValue.setText(format(dwellSlider.getValue() * 100));
        dwellSlider.valueProperty().addListener((o, a, b) -> dwellValue.setText(format(Math.round(b.doubleValue()) * 100.0)));
        dwellCheck.setOnAction(e -> {
            if (!syncing) ctx.update(st -> st.setDwellEnabled(dwellCheck.isSelected()));
        });
        animCheck.setOnAction(e -> {
            if (!syncing) ctx.update(st -> st.setAnimations(animCheck.isSelected()));
        });
        VBox interaction = card("Seleção e movimento",
                dwellCheck,
                row("Tempo de permanência", dwellSlider, dwellValue),
                muted("Com a permanência ativada, uma barra enche sob o botão e a ação é executada ao terminar. "
                        + "Para repetir, afaste o ponteiro e volte."),
                animCheck);

        // ---- Privacidade
        Button wipe = new Button(WIPE_TEXT);
        wipe.getStyleClass().addAll("vx-btn", "vx-danger");
        boolean[] armed = {false};
        PauseTransition disarm = new PauseTransition(Duration.seconds(5));
        disarm.setOnFinished(e -> { armed[0] = false; wipe.setText(WIPE_TEXT); });
        wipe.setOnAction(e -> {
            if (!armed[0]) {
                armed[0] = true;
                wipe.setText("Clique novamente para confirmar");
                disarm.playFromStart();
            } else {
                disarm.stop();
                armed[0] = false;
                wipe.setText(WIPE_TEXT);
                ctx.resetAndDeleteData();
                sync();
                status.accept("Dados locais apagados e preferências restauradas.");
            }
        });
        VBox privacy = card("Privacidade",
                muted("O VoxAssist AI guarda apenas estas preferências, em um arquivo no seu computador:"),
                new Label(ctx.store().file().toString()),
                muted("Nada é enviado pela internet. Textos digitados não são salvos."),
                wipe);

        VBox content = new VBox(20, title(), appearance, interaction, privacy);
        content.setPadding(new Insets(28));
        content.setMaxWidth(900);
        HBox.setHgrow(content, Priority.ALWAYS);
        setContent(content);

        sync();
    }

    /** Reflete as preferências atuais nos controles, sem disparar novas gravações. */
    private void sync() {
        syncing = true;
        try {
            Settings s = ctx.settings();
            themeButtons.get(s.getTheme()).setSelected(true);
            fontSlider.setValue(s.getFontSize());
            keySlider.setValue(s.getKeySize());
            dwellSlider.setValue(s.getDwellMillis() / 100.0);
            dwellCheck.setSelected(s.isDwellEnabled());
            animCheck.setSelected(s.isAnimations());
            picker.setValue(Color.web(s.getAccentColor()));
        } finally {
            syncing = false;
        }
    }

    // ---- helpers de interface

    private Slider slider(int min, int max, int value, int step, Label valueLabel, String unit,
                          java.util.function.IntConsumer onChange) {
        Slider sl = new Slider(min, max, value);
        sl.setBlockIncrement(step);
        sl.setPrefWidth(380);
        valueLabel.setText(value + unit);
        int[] last = {value};
        sl.valueProperty().addListener((o, a, b) -> {
            int v = (int) Math.round(b.doubleValue());
            valueLabel.setText(v + unit);
            if (!syncing && v != last[0]) {
                last[0] = v;
                onChange.accept(v);
            }
        });
        return sl;
    }

    private static String format(double ms) {
        return String.format("%.1f s", ms / 1000.0);
    }

    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255));
    }

    private static Label title() {
        Label l = new Label("Acessibilidade");
        l.getStyleClass().add("vx-h1");
        return l;
    }

    private static Label muted(String text) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.getStyleClass().add("vx-muted");
        return l;
    }

    private static HBox row(String label, Node... controls) {
        Label l = new Label(label);
        l.setMinWidth(200);
        HBox box = new HBox(16, l);
        box.setAlignment(Pos.CENTER_LEFT);
        box.getChildren().addAll(controls);
        return box;
    }

    private static VBox card(String heading, Node... children) {
        Label h = new Label(heading);
        h.getStyleClass().add("vx-h2");
        VBox box = new VBox(16, h);
        box.getChildren().addAll(children);
        box.getStyleClass().add("vx-card");
        return box;
    }
}
