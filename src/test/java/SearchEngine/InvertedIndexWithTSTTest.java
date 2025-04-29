package SearchEngine;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Parsing.StringDictionary;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.View.Controllers.LoadingController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class InvertedIndexWithTSTTest {
    private InvertedIndexWithTST index;
    private Address addr1, addr2, addr3;

    @BeforeEach
    void setUp() {
        addr1 = new Address(0f, 0f);
        addr1.setCity("Alpha");
        addr1.setStreet("Main");
        addr1.setHouseNumber("1");
        addr1.setPostalCode("1000");

        addr2 = new Address(0f, 0f);
        addr2.setCity("Alpha");
        addr2.setStreet("Second");
        addr2.setHouseNumber("2");
        addr2.setPostalCode("1000");

        addr3 = new Address(0f, 0f);
        addr3.setCity("Beta");
        addr3.setStreet("Main");
        addr3.setHouseNumber("1");
        addr3.setPostalCode("2000");


        index = new InvertedIndexWithTST(List.of(addr1, addr2, addr3), null);
    }

    @Test
    void searchExactToken() {
        Set<Address> results = index.get("Alpha");
        assertEquals(2, results.size(), "Should find two addresses in city Alpha");
        assertTrue(results.contains(addr1) && results.contains(addr2), "Results should contain addr1 and addr2");
    }

    @Test
    void searchNonexistent() {
        Set<Address> results = index.get("Gamma");
        assertTrue(results.isEmpty(), "Nonexistent token should yield empty set");
    }

    @Test
    void autocompleteProvidesSuggestions() {
        List<Address> suggestions = index.autoCompleteSearch("ma", 5);
        assertFalse(suggestions.isEmpty(), "Should return suggestions for prefix 'ma'");
        for (Address a : suggestions) {
            byte[] streetBytes = a.getStreet();
            String street = StringDictionary.getString(streetBytes);
            assertTrue(street.startsWith("ma"), "Each suggested address street should start with 'Ma'");
        }
    }

    @Test
    void autocompleteLimit() {
        List<Address> suggestions = index.autoCompleteSearch("", 2);
        assertTrue(suggestions.size() <= 2, "Should not return more than the specified limit");
    }
}