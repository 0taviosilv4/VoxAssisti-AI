package br.voxassist.core;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Estado compartilhado do aplicativo. Todos os módulos (teclado, voz, IA...)
 * recebem este objeto em vez de usar variáveis globais.
 * Quando uma preferência muda, os "ouvintes" registrados são avisados.
 */
public final class AppContext {

    private static final Logger LOG = Logger.getLogger(AppContext.class.getName());

    private final Settings settings;
    private final SettingsStore store;
    private final List<Runnable> listeners = new CopyOnWriteArrayList<>();

    public AppContext(Settings settings, SettingsStore store) {
        this.settings = settings;
        this.store = store;
    }

    public Settings settings() { return settings; }
    public SettingsStore store() { return store; }

    public void addListener(Runnable listener) { listeners.add(listener); }

    /** Altera preferências, salva em disco e avisa a interface. */
    public void update(Consumer<Settings> change) {
        change.accept(settings);
        try {
            store.save(settings);
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Não foi possível salvar as preferências", e);
        }
        notifyListeners();
    }

    /** Apaga os dados locais e restaura os valores padrões. */
    public void resetAndDeleteData() {
        try {
            store.delete();
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Não foi possível apagar as preferências", e);
        }
        settings.copyFrom(new Settings());
        notifyListeners();
    }

    private void notifyListeners() {
        for (Runnable r : listeners) r.run();
    }
}
