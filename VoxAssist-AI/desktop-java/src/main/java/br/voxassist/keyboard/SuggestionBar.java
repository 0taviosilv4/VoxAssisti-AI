package br.voxassist.keyboard;

import br.voxassist.core.AppContext;
import br.voxassist.core.SuggestionProvider;
import br.voxassist.core.TextUtils;
import br.voxassist.ui.widget.DwellButton;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;

import java.util.List;

/**
 * Barra de sugestões de palavras. Pergunta ao {@link SuggestionProvider} a cada mudança
 * no texto e mostra até 5 sugestões; escolher uma substitui a palavra atual.
 */
public final class SuggestionBar extends HBox {

    private static final int MAX = 5;

    private final AppContext ctx;
    private final TextArea editor;
    private SuggestionProvider provider = SuggestionProvider.NONE;

    public SuggestionBar(AppContext ctx, TextArea editor) {
        this.ctx = ctx;
        this.editor = editor;
        setSpacing(10);
        setAlignment(Pos.CENTER_LEFT);
        setMinHeight(56);
        getStyleClass().add("vx-suggestions");
        editor.textProperty().addListener((o, a, b) -> refresh());
        editor.caretPositionProperty().addListener((o, a, b) -> refresh());
        refresh();
    }

    public void setProvider(SuggestionProvider provider) {
        this.provider = provider == null ? SuggestionProvider.NONE : provider;
        refresh();
    }

    private void refresh() {
        getChildren().clear();
        String text = editor.getText() == null ? "" : editor.getText();
        int caret = editor.getCaretPosition();
        String prefix = TextUtils.currentWordPrefix(text, caret);
        List<String> words = prefix.isEmpty() ? List.of() : provider.suggest(prefix, MAX);

        if (words.isEmpty()) {
            Label hint = new Label(provider == SuggestionProvider.NONE
                    ? "Sugestões de palavras: o motor de previsão será ativado na Etapa 4."
                    : "Sem sugestões para esta palavra.");
            hint.getStyleClass().add("vx-muted");
            getChildren().add(hint);
            return;
        }
        for (String w : words) {
            DwellButton chip = new DwellButton(ctx, w, null, () -> apply(w))
                    .withStyle("vx-chip").noFocus();
            getChildren().add(chip);
        }
    }

    private void apply(String word) {
        String text = editor.getText();
        int caret = editor.getCaretPosition();
        int start = TextUtils.currentWordStart(text, caret);
        editor.replaceText(start, caret, word + " ");
    }
}
