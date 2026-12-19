package br.voxassist.ui;

import br.voxassist.core.AppContext;
import br.voxassist.ui.widget.DwellButton;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Tela de emergência em tela cheia: mensagem enorme e legível a distância para chamar
 * a atenção de quem está por perto. O pulso é lento (cerca de 1 vez a cada 2 s), bem abaixo
 * do limite de 3 piscadas por segundo das diretrizes de fotossensibilidade, e é
 * desligado se o usuário desativar as animações.
 * Sirene e aviso a contatos serão adicionados em etapas futuras, com consentimento do usuário.
 */
public final class EmergencyOverlay extends StackPane {

    private final AppContext ctx;
    private final Label title = new Label("PRECISO DE AJUDA");
    private final Timeline pulse = new Timeline(
            new KeyFrame(Duration.ZERO, new KeyValue(title.opacityProperty(), 1.0)),
            new KeyFrame(Duration.seconds(1), new KeyValue(title.opacityProperty(), 0.6)));

    public EmergencyOverlay(AppContext ctx, Runnable onClose) {
        this.ctx = ctx;
        getStyleClass().add("vx-emergency");
        setVisible(false);

        title.getStyleClass().add("vx-emergency-title");
        Label sub = new Label("Por favor, venha até mim agora.\nEm caso de urgência, ligue 192 (SAMU).");
        sub.getStyleClass().add("vx-emergency-text");
        sub.setWrapText(true);
        sub.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        DwellButton close = new DwellButton(ctx, "Estou bem — fechar", null, onClose)
                .withStyle("vx-btn", "vx-emergency-close");
        close.setPrefSize(360, 80);

        VBox box = new VBox(32, title, sub, close);
        box.setAlignment(Pos.CENTER);
        getChildren().add(box);

        pulse.setCycleCount(Animation.INDEFINITE);
        pulse.setAutoReverse(true);
    }

    public void open() {
        setVisible(true);
        title.setOpacity(1.0);
        if (ctx.settings().isAnimations()) pulse.play();
    }

    public void close() {
        pulse.stop();
        title.setOpacity(1.0);
        setVisible(false);
    }
}
