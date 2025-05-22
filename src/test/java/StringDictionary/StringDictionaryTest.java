package StringDictionary;

import com.mapofdenmark.Model.ADT.StringDictionary;
import it.unimi.dsi.fastutil.bytes.Byte2CharOpenHashMap;
import it.unimi.dsi.fastutil.chars.Char2ByteOpenHashMap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class StringDictionaryTest {

    @BeforeEach
    void resetMappings() {
        StringDictionary.setAlphabet(new Char2ByteOpenHashMap());
        StringDictionary.setReverseAlphabet(new Byte2CharOpenHashMap());
    }

    @Test
    void testGetByteCharAndGetStringRoundTrip() {
        String original = "AbC!";
        byte[] encoded = StringDictionary.getByteChar(original);
        String decoded = StringDictionary.getString(encoded);
        assertEquals("abc!", decoded);
    }

    @Test
    void testSplitStringIntoWords() {
        String sentence = "Hello   World test";
        List<byte[]> tokens = StringDictionary.split(sentence);
        assertEquals(3, tokens.size());
        List<String> words = tokens.stream().map(StringDictionary::getString).collect(Collectors.toList());
        assertIterableEquals(List.of("hello", "world", "test"), words);
    }

    @Test
    void testSplitBytesDoesSameAsSplitString() {
        String text = "One Two";
        byte[] encoded = StringDictionary.getByteChar(text);
        List<byte[]> tokensFromString = StringDictionary.split(text);
        List<byte[]> tokensFromBytes = StringDictionary.split(encoded);
        assertEquals(tokensFromString.size(), tokensFromBytes.size());
        for (int i = 0; i < tokensFromString.size(); i++) {
            assertArrayEquals(tokensFromString.get(i), tokensFromBytes.get(i));
        }
    }

    @Test
    void testAlphabetSizeAndMappings() {
        StringDictionary.getByteChar("aaab");
        assertEquals(2, StringDictionary.alphabetSize());

        Map<Character, Byte> forward = StringDictionary.getAlphabet();
        Map<Byte, Character> reverse = StringDictionary.getReverseAlphabet();

        assertTrue(forward.containsKey('a'));
        assertTrue(forward.containsKey('b'));
        byte codeA = forward.get('a');
        byte codeB = forward.get('b');
        assertEquals('a', reverse.get(codeA));
        assertEquals('b', reverse.get(codeB));
    }

    @Test
    void testGetStringWithNullReturnsNull() {
        assertNull(StringDictionary.getString(null));
    }

    @Test
    void testCapitalizeNormal() {
        String input = "hello, world. test";
        String expected = "Hello, World. Test";
        assertEquals(expected, StringDictionary.capitalize(input));
    }

    @Test
    void testCapitalizeNull() {
        assertNull(StringDictionary.capitalize(null));
    }
}
