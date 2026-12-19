package br.voxassist.ui.widget;

import br.voxassist.core.AppContext;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * Botão que pode ser acionado de duas formas:
 *  1) clique normal (mouse, toque, teclado: Enter/Espaço);
 *  2) permanência ("dwell"): ao manter o ponteiro sobre o botão pelo tempo configurado,
 *     uma barra de progresso enche e a ação é executada, sem precisar clicar.
 *
 * O rastreamento ocular (Etapa 5) usará exatamente os mesmos métodos
 * {@link #startDwell()} e {@link #cancelDwell()} quando o olhar entrar/sair do botão.
 * Depois de acionar, é preciso sair e entrar de novo para repetir (evita acionamentos repetidos).
 */
public final class DwellButton extends StackPane {

    private final AppContext ctx;
    private final Button button = new Button();
    private final Rectangle bar = new Rectangle(0, 7);
    private final Runnable action;
    private Timeline timeline;

    public DwellButton(AppContext ctx, String text, Node graphic, Runnable action) {
        this.ctx = ctx;
        this.action = action;

        if (text != null) {
            button.setText(text);
            button.setAccessibleText(text);
        }
        if (graphic != null) {
            button.setGraphic(graphic);
            button.setGraphicTextGap(12);
        }
        button.setFocusTraversable(true);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMaxHeight(Double.MAX_VALUE);
        button.setOnAction(e -> action.run());

        bar.getStyleClass().add("dwell-bar");
        bar.setMouseTransparent(true);
        StackPane.setAlignment(bar, Pos.BOTTOM_LEFT);

        getChildren().addAll(button, bar);
        setOnMouseEntered(e -> startDwell());
        setOnMouseExited(e -> cancelDwell());
    }

    public Button button() { return button; }

    public DwellButton withStyle(String... classes) {
        button.getStyleClass().addAll(classes);
        return this;
    }

    public DwellButton accessibleText(String text) {
        button.setAccessibleText(text);
        return this;
    }

    /** Evita roubar o foco do campo de texto (útil nas teclas do teclado virtual). */
    public DwellButton noFocus() {
        button.setFocusTraversable(false);
        return this;
    }

    public void setText(String text) { button.setText(text); }

    /** Inicia a contagem de permanência (se o recurso estiver ativado nas preferências). */
    public void startDwell() {
        if (!ctx.settings().isDwellEnabled() || isDisabled()) return;
        cancelDwell();
        double target = Math.max(getWidth(), 1);
        timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(bar.widthProperty(), 0)),
                new KeyFrame(Duration.millis(ctx.settings().getDwellMillis()),
                        new KeyValue(bar.widthProperty(), target)));
        timeline.setOnFinished(e -> {
            bar.setWidth(0);
            action.run();
        });
        timeline.play();
    }

    public void cancelDwell() {
        if (timeline != null) {
            timeline.stop();
            timeline = null;
        }
        bar.setWidth(0);
    }
}
