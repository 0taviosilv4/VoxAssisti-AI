package br.voxassist.core;

/** Funções de texto usadas pela área de escrita e pelas sugestões de palavras. */
public final class TextUtils {
    private TextUtils() { }

    /** Índice onde começa a palavra que está sendo digitada (antes do cursor). */
    public static int currentWordStart(String text, int caret) {
        int i = Math.min(Math.max(caret, 0), text.length());
        while (i > 0 && Character.isLetter(text.charAt(i - 1))) i--;
        return i;
    }

    /** Parte da palavra já digitada até o cursor; vazio se o cursor está após um espaço. */
    public static String currentWordPrefix(String text, int caret) {
        int end = Math.min(Math.max(caret, 0), text.length());
        return text.substring(currentWordStart(text, end), end);
    }

    /** Resume um texto longo para mensagens de status. */
    public static String abbreviate(String text, int max) {
        String t = text.strip().replaceAll("\\s+", " ");
        return t.length() <= max ? t : t.substring(0, Math.max(0, max - 1)) + "…";
    }
}
