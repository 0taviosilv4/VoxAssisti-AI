package br.voxassist;

/**
 * Ponto de entrada "comum" (sem herdar de Application).
 * É útil para empacotar o app em um JAR executável, pois o JavaFX
 * exige que a classe principal de um JAR não seja uma subclasse de Application.
 */
public final class Main {
    private Main() { }

    public static void main(String[] args) {
        VoxAssistApp.main(args);
    }
}
