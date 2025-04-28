package SearchEngine;

import com.mapofdenmark.Model.searchEngine.TernarySearchTree;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TernarySearchTreeTest {
    private TernarySearchTree tst;

    @BeforeEach
    void setUp() {
        tst = new TernarySearchTree();
    }

    @Test
    void insertThenGetShouldReturnToken() {
        byte[] token = "abc".getBytes();
        tst.insert(token);
        byte[] found = tst.get("abc");
        assertArrayEquals(token, found, "Inserted token should be retrievable");
    }

    @Test
    void getNonexistentReturnsNull() {
        assertNull(tst.get("nope"), "Nonexistent token should return null");
    }

    @Test
    void autocompleteReturnsExactAndCompletions() {
        byte[] a = "app".getBytes();
        byte[] b = "apple".getBytes();
        byte[] c = "application".getBytes();
        tst.insert(a);
        tst.insert(b);
        tst.insert(c);

        List<byte[]> suggestions = tst.autocomplete("app".getBytes(), 10);
        assertTrue(suggestions.stream().anyMatch(s -> new String(s).equals("app")));
        assertTrue(suggestions.stream().anyMatch(s -> new String(s).equals("apple")));
        assertTrue(suggestions.stream().anyMatch(s -> new String(s).equals("application")));
    }

    @Test
    void autocompleteRespectsLimit() {
        for (int i = 0; i < 5; i++) {
            tst.insert(("pre" + i).getBytes());
        }
        List<byte[]> suggestions = tst.autocomplete("pre".getBytes(), 3);
        assertEquals(3, suggestions.size(), "Should not exceed limit");
    }
}