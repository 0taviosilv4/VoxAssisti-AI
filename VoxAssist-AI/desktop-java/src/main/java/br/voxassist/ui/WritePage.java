package br.voxassist.ui;

import br.voxassist.core.AppContext;
import br.voxassist.core.TextUtils;
import br.voxassist.keyboard.KeyboardListener;
import br.voxassist.keyboard.KeyboardView;
import br.voxassist.keyboard.SuggestionBar;
import br.voxassist.ui.widget.DwellButton;
import br.voxassist.ui.widget.Icons;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

/** Página principal: área de escrita, ações rápidas, sugestões e teclado virtual. */
public final class WritePage extends VBox {

    private final TextArea editor = new TextArea();

    public WritePage(AppContext ctx, Consumer<String> status) {
        setSpacing(16);
        setPadding(new Insets(20, 28, 20, 28));

        editor.setWrapText(true);
        editor.setPromptText("Escreva aqui usando o teclado virtual ou o teclado do computador…");
        editor.getStyleClass().add("vx-editor");
        editor.setAccessibleText("Área de escrita");
        VBox.setVgrow(editor, Priority.ALWAYS);

        KeyboardListener listener = new KeyboardListener() {
            @Override public void onText(String text) { editor.replaceSelection(text); }
            @Override public void onBackspace() { editor.deletePreviousChar(); }
            @Override public void onEnter() { editor.replaceSelection("\n"); }
        };
        KeyboardView keyboard = new KeyboardView(ctx, listener);
        ctx.addListener(keyboard::rebuild);

        DwellButton speak = new DwellButton(ctx, "Falar", Icons.of(Icons.VOLUME), () -> {
            String text = editor.getText() == null ? "" : editor.getText().strip();
            if (text.isEmpty()) {
                status.accept("Escreva algo antes de usar o botão Falar.");
            } else {
                status.accept("A síntese de voz chega na Etapa 3. Texto pronto: \""
                        + TextUtils.abbreviate(text, 60) + "\"");
            }
        }).withStyle("vx-btn", "vx-primary");

        DwellButton erase = new DwellButton(ctx, "Apagar", Icons.of(Icons.BACKSPACE),
                () -> { editor.deletePreviousChar(); editor.requestFocus(); }).withStyle("vx-btn");
        DwellButton undo = new DwellButton(ctx, "Desfazer", Icons.of(Icons.UNDO),
                () -> { editor.undo(); editor.requestFocus(); }).withStyle("vx-btn");
        DwellButton clear = new DwellButton(ctx, "Limpar tudo", Icons.of(Icons.DELETE), () -> {
            editor.clear();
            status.accept("Texto limpo. Use Desfazer para recuperar.");
            editor.requestFocus();
        }).withStyle("vx-btn");

        HBox actions = new HBox(12, speak, erase, undo, clear);
        actions.setAlignment(Pos.CENTER_LEFT);

        SuggestionBar suggestions = new SuggestionBar(ctx, editor);

        HBox keyboardWrap = new HBox(keyboard);
        keyboardWrap.setAlignment(Pos.CENTER);
        keyboardWrap.getStyleClass().add("vx-keyboard-panel");

        getChildren().addAll(editor, actions, suggestions, keyboardWrap);
    }
}
