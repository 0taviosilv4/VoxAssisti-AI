package br.voxassist.ui;

import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/** Página de um módulo que será entregue em uma etapa futura: mostra o que virá e quando. */
public final class InfoPage extends VBox {

    public InfoPage(String title, String stage, String description, List<String> features) {
        setPadding(new Insets(28));
        VBox card = new VBox(14);
        card.getStyleClass().add("vx-card");
        card.setMaxWidth(820);

        Label badge = new Label("Em desenvolvimento • " + stage);
        badge.getStyleClass().add("vx-badge");
        Label h = new Label(title);
        h.getStyleClass().add("vx-h1");
        Label d = new Label(description);
        d.setWrapText(true);
        d.getStyleClass().add("vx-muted");
        card.getChildren().addAll(badge, h, d);

        for (String f : features) {
            Label item = new Label("•  " + f);
            item.setWrapText(true);
            card.getChildren().add(item);
        }
        getChildren().add(card);
    }
}
