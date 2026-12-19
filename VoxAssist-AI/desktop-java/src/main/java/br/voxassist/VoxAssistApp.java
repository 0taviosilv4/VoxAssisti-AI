package br.voxassist;

import br.voxassist.core.AppContext;
import br.voxassist.core.Settings;
import br.voxassist.core.SettingsStore;
import br.voxassist.ui.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

/** Aplicação JavaFX: cria o contexto, a janela principal e carrega o CSS. */
public class VoxAssistApp extends Application {

    @Override
    public void start(Stage stage) {
        SettingsStore store = new SettingsStore(SettingsStore.defaultPath());
        Settings settings = store.load();
        AppContext context = new AppContext(settings, store);

        MainView mainView = new MainView(context);
        Scene scene = new Scene(mainView.getRoot(), 1360, 860);
        scene.getStylesheets().add(
                getClass().getResource("/br/voxassist/ui/app.css").toExternalForm());

        stage.setTitle("VoxAssist AI");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
