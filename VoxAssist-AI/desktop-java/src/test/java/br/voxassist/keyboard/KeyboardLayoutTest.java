package br.voxassist.keyboard;

import static org.junit.jupiter.api.Assertions.*;

import br.voxassist.keyboard.KeyboardLayout.Key;
import br.voxassist.keyboard.KeyboardLayout.KeyType;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class KeyboardLayoutTest {

    private static List<Key> flat(List<List<Key>> rows) {
        return rows.stream().flatMap(List::stream).toList();
    }

    private static long count(List<Key> keys, KeyType type) {
        return keys.stream().filter(k -> k.type() == type).count();
    }

    @Test
    void lettersLayoutHasPortugueseCharacters() {
        List<Key> keys = flat(KeyboardLayout.letters());
        Set<String> values = new HashSet<>();
        keys.forEach(k -> values.add(k.value()));
        for (String c : List.of("ç", "ã", "õ", "é", "ê", "á", "ú")) assertTrue(values.contains(c), c);
        assertEquals(5, KeyboardLayout.letters().size());
    }

    @Test
    void everyLayoutHasExactlyOneSpaceAndBackspace() {
        for (var layout : List.of(KeyboardLayout.letters(), KeyboardLayout.numbers())) {
            List<Key> keys = flat(layout);
            assertEquals(1, count(keys, KeyType.SPACE));
            assertEquals(1, count(keys, KeyType.BACKSPACE));
            assertEquals(1, count(keys, KeyType.ENTER));
            assertEquals(1, count(keys, KeyType.MODE));
        }
    }

    @Test
    void charactersAreUniqueInsideEachLayout() {
        for (var layout : List.of(KeyboardLayout.letters(), KeyboardLayout.numbers())) {
            Set<String> seen = new HashSet<>();
            for (Key k : flat(layout)) {
                if (k.type() == KeyType.CHAR) assertTrue(seen.add(k.value()), "repetida: " + k.value());
            }
        }
    }

    @Test
    void numbersLayoutHasAllDigits() {
        Set<String> values = new HashSet<>();
        flat(KeyboardLayout.numbers()).forEach(k -> values.add(k.value()));
        for (int d = 0; d <= 9; d++) assertTrue(values.contains(Integer.toString(d)));
    }

    @Test
    void onlyLetterKeysReportIsLetter() {
        for (Key k : flat(KeyboardLayout.letters())) {
            if (k.type() != KeyType.CHAR) assertFalse(k.isLetter());
        }
        assertTrue(new Key("ç", "ç", KeyType.CHAR, 1).isLetter());
        assertFalse(new Key(",", ",", KeyType.CHAR, 1).isLetter());
    }
}
