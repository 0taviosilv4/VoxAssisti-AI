package br.voxassist.keyboard;

import br.voxassist.core.AppContext;
import br.voxassist.keyboard.KeyboardLayout.Key;
import br.voxassist.ui.widget.DwellButton;
import br.voxassist.ui.widget.Icons;
import javafx.geometry.Pos;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Teclado virtual. O tamanho das teclas e o tempo de seleção vêm das preferências.
 * O que o teclado "digita" é enviado a um {@link KeyboardListener}.
 */
public final class KeyboardView extends VBox {

    private static final double GAP = 8;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");

    private final AppContext ctx;
    private final KeyboardListener listener;
    private final Map<DwellButton, Key> letterKeys = new LinkedHashMap<>();
    private DwellButton shiftButton;
    private boolean shift = false;
    private boolean numbers = false;

    public KeyboardView(AppContext ctx, KeyboardListener listener) {
        this.ctx = ctx;
        this.listener = listener;
        setSpacing(GAP);
        setAlignment(Pos.CENTER);
        rebuild();
    }

    /** Recria as teclas (ex.: depois de mudar o tamanho nas preferências). */
    public void rebuild() {
        getChildren().clear();
        letterKeys.clear();
        shiftButton = null;

        for (var row : numbers ? KeyboardLayout.numbers() : KeyboardLayout.letters()) {
            HBox box = new HBox(GAP);
            box.setAlignment(Pos.CENTER);
            for (Key key : row) box.getChildren().add(createKey(key));
            getChildren().add(box);
        }
        refreshLabels();
    }

    private DwellButton createKey(Key key) {
        DwellButton b = switch (key.type()) {
            case CHAR -> new DwellButton(ctx, key.label(), null, () -> typeChar(key));
            case SHIFT -> new DwellButton(ctx, key.label(), null, this::toggleShift);
            case BACKSPACE -> new DwellButton(ctx, null, Icons.of(Icons.BACKSPACE), listener::onBackspace)
                    .accessibleText("Apagar");
            case SPACE -> new DwellButton(ctx, key.label(), null, () -> listener.onText(" "));
            case ENTER -> new DwellButton(ctx, key.label(), null, listener::onEnter);
            case MODE -> new DwellButton(ctx, key.label(), null, this::toggleMode);
        };
        b.noFocus().withStyle("vx-key");
        if (key.type() != KeyboardLayout.KeyType.CHAR) b.withStyle("vx-key-special");

        int size = ctx.settings().getKeySize();
        b.setPrefSize(key.weight() * size + (key.weight() - 1) * GAP, size);
        b.setMinSize(b.getPrefWidth(), b.getPrefHeight());
        if (key.type() == KeyboardLayout.KeyType.SHIFT) shiftButton = b;
        if (key.isLetter()) letterKeys.put(b, key);
        return b;
    }

    private void typeChar(Key key) {
        String out = (shift && key.isLetter()) ? key.value().toUpperCase(PT_BR) : key.value();
        if (shift) {
            shift = false;
            refreshLabels();
        }
        listener.onText(out);
    }

    private void toggleShift() {
        shift = !shift;
        refreshLabels();
    }

    private void toggleMode() {
        numbers = !numbers;
        rebuild();
    }

    /** Atualiza maiúsculas/minúsculas sem recriar as teclas. */
    private void refreshLabels() {
        letterKeys.forEach((btn, key) ->
                btn.setText(shift ? key.value().toUpperCase(PT_BR) : key.value()));
        if (shiftButton != null) {
            var classes = shiftButton.button().getStyleClass();
            classes.remove("vx-key-active");
            if (shift) classes.add("vx-key-active");
        }
    }
}
