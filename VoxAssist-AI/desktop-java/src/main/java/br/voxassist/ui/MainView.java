package br.voxassist.ui;

import br.voxassist.core.AppContext;
import br.voxassist.ui.widget.DwellButton;
import br.voxassist.ui.widget.Icons;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Janela principal: barra lateral de navegação, barra superior com emergência, páginas e status. */
public final class MainView {

    private final AppContext ctx;
    private final StackPane root = new StackPane();
    private final StackPane pageHost = new StackPane();
    private final Label pageTitle = new Label();
    private final Label status = new Label("Pronto.");
    private final BorderPane layout = new BorderPane();
    private final EmergencyOverlay emergency;
    private final Map<String, Node> pages = new LinkedHashMap<>();
    private final Map<String, String> titles = new LinkedHashMap<>();
    private final ToggleGroup nav = new ToggleGroup();
    private Node current;

    public MainView(AppContext ctx) {
        this.ctx = ctx;
        emergency = new EmergencyOverlay(ctx, this::closeEmergency);

        registerPages();

        BorderPane main = new BorderPane();
        main.setTop(buildTopBar());
        main.setCenter(pageHost);
        main.setBottom(buildStatusBar());
        layout.setLeft(buildSidebar());
        layout.setCenter(main);

        root.getChildren().addAll(layout, emergency);
        root.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE && emergency.isVisible()) closeEmergency();
        });

        ctx.addListener(() -> ThemeManager.apply(root, ctx.settings()));
        ThemeManager.apply(root, ctx.settings());
        show("write");
    }

    public StackPane getRoot() { return root; }

    private void registerPages() {
        add("write", "Escrever", new WritePage(ctx, this::setStatus));
        add("ai", "Assistente de IA", new InfoPage("Assistente de IA", "Etapas 4 e 6",
                "Converse com um modelo de IA local (Ollama) ou conecte outros agentes. "
                        + "Nada será executado sem a sua permissão.",
                List.of("Previsão de palavras e sugestões de frases",
                        "Interpretação de comandos escritos",
                        "Camada de integração substituível para agentes externos (ex.: projetos JARVIS)",
                        "O uso de IA é sempre opcional")));
        add("computer", "Controle do computador", new InfoPage("Controle do computador", "Etapa 6",
                "O agente mostra o que vai fazer e só executa depois da sua confirmação.",
                List.of("Abrir programas, sites e pastas",
                        "Ajustar volume e controlar mídia",
                        "Permissões por tipo de ação",
                        "Botão de interrupção imediata",
                        "Confirmação obrigatória para enviar mensagens, excluir arquivos ou comprar")));
        add("hearing", "Audição", new InfoPage("Acessibilidade auditiva", "Etapa 7",
                "Recursos para pessoas surdas ou com deficiência auditiva.",
                List.of("Transcrição de conversas em tempo real e legendas",
                        "Identificação de sons ambientais",
                        "Alertas visuais para campainha e alarmes",
                        "Histórico de transcrições opcional")));
        add("voice", "Voz", new InfoPage("Configurações de voz", "Etapas 3 e 8",
                "Transforma o texto escrito em voz, em português do Brasil.",
                List.of("Texto para voz com controle de velocidade, volume e escolha de voz",
                        "Frases favoritas faladas com um toque",
                        "Voz personalizada somente com consentimento explícito da própria pessoa",
                        "Exclusão das gravações a qualquer momento")));
        add("accessibility", "Acessibilidade", new AccessibilityPage(ctx, this::setStatus));
    }

    private void add(String id, String title, Node page) {
        pages.put(id, page);
        titles.put(id, title);
    }

    private Node buildSidebar() {
        VBox box = new VBox(8);
        box.getStyleClass().add("vx-sidebar");
        box.setPrefWidth(280);
        box.setMinWidth(280);

        Label brand = new Label("VoxAssist AI");
        brand.getStyleClass().add("vx-brand");
        Label tag = new Label("Comunicação e autonomia");
        tag.getStyleClass().add("vx-muted");
        VBox header = new VBox(2, brand, tag);
        header.setPadding(new Insets(4, 8, 20, 8));
        box.getChildren().add(header);

        String[][] items = {
                {"write", Icons.EDIT}, {"ai", Icons.SPARKLE}, {"computer", Icons.COMPUTER},
                {"hearing", Icons.BELL}, {"voice", Icons.MIC}, {"accessibility", Icons.TUNE}};
        for (String[] it : items) {
            ToggleButton b = new ToggleButton(titles.get(it[0]), Icons.of(it[1]));
            b.setGraphicTextGap(14);
            b.setToggleGroup(nav);
            b.getStyleClass().add("vx-nav");
            b.setMaxWidth(Double.MAX_VALUE);
            b.setOnAction(e -> {
                b.setSelected(true);
                show(it[0]);
            });
            b.setUserData(it[0]);
            box.getChildren().add(b);
        }
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        Label version = new Label("v0.1.0 • Código aberto (MIT)");
        version.getStyleClass().add("vx-muted");
        box.getChildren().addAll(spacer, version);
        return box;
    }

    private Node buildTopBar() {
        pageTitle.getStyleClass().add("vx-h1");
        DwellButton sos = new DwellButton(ctx, "EMERGÊNCIA", Icons.of(Icons.WARNING), this::openEmergency)
                .withStyle("vx-btn", "vx-danger");
        sos.accessibleText("Botão de emergência");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox bar = new HBox(16, pageTitle, spacer, sos);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(20, 28, 4, 28));
        return bar;
    }

    private Node buildStatusBar() {
        status.setWrapText(true);
        HBox bar = new HBox(status);
        bar.getStyleClass().add("vx-status");
        return bar;
    }

    private void show(String id) {
        Node next = pages.get(id);
        if (next == null || next == current) return;
        current = next;
        pageHost.getChildren().setAll(next);
        pageTitle.setText(titles.get(id));
        nav.getToggles().stream()
                .filter(t -> id.equals(t.getUserData()))
                .findFirst().ifPresent(t -> t.setSelected(true));
        if (ctx.settings().isAnimations()) {
            next.setOpacity(0);
            FadeTransition ft = new FadeTransition(Duration.millis(180), next);
            ft.setToValue(1);
            ft.play();
        } else {
            next.setOpacity(1);
        }
    }

    private void openEmergency() {
        layout.setDisable(true);
        emergency.open();
        emergency.requestFocus();
        setStatus("Modo de emergência ativado. Pressione Esc ou use o botão para fechar.");
    }

    private void closeEmergency() {
        emergency.close();
        layout.setDisable(false);
        setStatus("Modo de emergência encerrado.");
    }

    private void setStatus(String message) { status.setText(message); }
}
