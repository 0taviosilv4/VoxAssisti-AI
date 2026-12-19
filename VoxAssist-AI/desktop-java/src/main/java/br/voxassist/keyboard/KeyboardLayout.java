package br.voxassist.keyboard;

import java.util.ArrayList;
import java.util.List;

/** Descreve as teclas do teclado virtual (português do Brasil), sem depender de JavaFX. */
public final class KeyboardLayout {
    private KeyboardLayout() { }

    public enum KeyType { CHAR, SHIFT, BACKSPACE, SPACE, ENTER, MODE }

    /** @param weight largura relativa (1 = uma tecla padrão) */
    public record Key(String label, String value, KeyType type, double weight) {
        public boolean isLetter() {
            return type == KeyType.CHAR && Character.isLetter(value.codePointAt(0));
        }
    }

    public static List<List<Key>> letters() {
        List<Key> row3 = new ArrayList<>();
        row3.add(special("Aa", KeyType.SHIFT, 1.5));
        row3.addAll(chars("zxcvbnm"));
        row3.add(special("", KeyType.BACKSPACE, 1.5));

        List<Key> bottom = new ArrayList<>();
        bottom.add(special("123", KeyType.MODE, 1.5));
        bottom.add(ch(","));
        bottom.add(special("Espaço", KeyType.SPACE, 4.5));
        bottom.add(ch("."));
        bottom.add(ch("?"));
        bottom.add(ch("!"));
        bottom.add(special("Enter", KeyType.ENTER, 1.5));

        return List.of(chars("qwertyuiop"), chars("asdfghjklç"), row3, chars("áàâãéêíóôõú"), bottom);
    }

    public static List<List<Key>> numbers() {
        List<Key> bottom = new ArrayList<>();
        bottom.add(special("ABC", KeyType.MODE, 1.5));
        bottom.add(special("Espaço", KeyType.SPACE, 5.5));
        bottom.add(special("", KeyType.BACKSPACE, 1.5));
        bottom.add(special("Enter", KeyType.ENTER, 1.5));
        return List.of(chars("1234567890"), chars("-/:;()$&@\""), chars("!?.,'%+=#*"), bottom);
    }

    private static List<Key> chars(String s) {
        List<Key> keys = new ArrayList<>();
        s.codePoints().forEach(cp -> keys.add(ch(new String(Character.toChars(cp)))));
        return keys;
    }

    private static Key ch(String s) { return new Key(s, s, KeyType.CHAR, 1.0); }

    private static Key special(String label, KeyType type, double weight) {
        return new Key(label, "", type, weight);
    }
}
