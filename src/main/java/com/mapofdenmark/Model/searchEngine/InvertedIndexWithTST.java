package com.mapofdenmark.Model.searchEngine;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.ADT.StringDictionary;
import com.mapofdenmark.Controller.UIControllers.LoadingController;
import com.mapofdenmark.Model.KDTree.QuickSelect;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

/**
 * An inverted index over Address tokens using a Ternary Search Tree (TST) for efficient
 * prefix-based autocomplete and exact token lookup.
 * <p>
 * Breaks each Address into byte[] tokens for city, street, house number, and postal code,
 * indexes them in a hash map for intersection-based search and inserts tokens into a TST
 * for prefix queries.
 */
public class InvertedIndexWithTST implements Serializable {
    @Serial
    private static final long serialVersionUID = 3820720795947683801L;

    /**
     * Maps each token (byte[] representation) to the set of Addresses containing that token.
     */
    private Object2ObjectOpenCustomHashMap<byte[], Set<Address>> tokenMap;

    /**
     * Ternary Search Tree storing all tokens for fast prefix-based autocomplete.
     */
    private TernarySearchTree tst;

    /**
     * Constructs an inverted index and builds it over the given list of addresses.
     *
     * @param addresses initial list of addresses to index
     *
     * Worst-Case Runtime: O(N * T * L) N =number of addresses, T =  average number of tokens per address, L = average length of a token.
     */
    public InvertedIndexWithTST(List<Address> addresses, LoadingController lc) {

        tokenMap = new Object2ObjectOpenCustomHashMap<>(new ByteArrayStrategy());
        tst = new TernarySearchTree();
        if(lc != null) {
            lc.updateInfoText("Adding addresses...", true);
        }
        for (Address address : addresses) {
            addAddress(address);
        }
        if(lc != null) {
            lc.updateAddressOffset();
        }

    }

    /**
     * Adds a single Address into the inverted index and TST by tokenizing its fields.
     *
     * @param address the Address to index
     *
     * Worst-Case Runtime: O(T * L) T =  average number of tokens per address, L = average length of a token.
     */
    public void addAddress(Address address) {
        Set<byte[]> tokens = tokenize(address);
        for (byte[] token : tokens) {
            tokenMap.computeIfAbsent(token, k -> new HashSet<>()).add(address);
            tst.insert(token);
        }
    }

    /**
     * Splits city, street, house number, and postal code fields of an Address into tokens.
     *
     * @param address the Address to tokenize
     * @return set of byte[] tokens extracted from the address
     * Worst-Case Runtime: O(T)
     */
    private Set<byte[]> tokenize(Address address) {
           Set<byte[]> tokens = new HashSet<>();
           if (address.getCity() != null) {
               tokens.addAll(StringDictionary.split(address.getCity()));
           }
           if (address.getStreet() != null) {
               tokens.addAll(StringDictionary.split(address.getStreet()));
           }
           if (address.getHouseNumber() != null) {
               tokens.addAll(StringDictionary.split(address.getHouseNumber()));
           }
           if (address.getPostalCode() != null) {
               tokens.addAll(StringDictionary.split(address.getPostalCode()));
           }

        return tokens;
    }

    /**
     * Searches for addresses matching all tokens in the query (intersection semantics).
     * Splits the query into tokens, retrieves the sets of addresses for each token,
     * and returns their intersection.
     *
     * @param query space-delimited text query
     * @return set of Addresses containing all query tokens, or empty set if none match
     *
     * Worst-Case Runtime: O(Q * A) Q = number of tokens in the query, A = average size of the address sets in tokenMap.
     */
    public Set<Address> get(String query) {
        List<byte[]> queryTokens = StringDictionary.split(query);
        Set<Address> result = null;

        for (byte[] token : queryTokens) {
            Set<Address> addressesForToken = tokenMap.get(token);
            if (addressesForToken == null) {
                return Collections.emptySet();
            }
            if (result == null) {
                result = new HashSet<>(addressesForToken);
            } else {
                result.retainAll(addressesForToken);
            }
            if (result.isEmpty()) {
                return result;
            }
        }
        return result != null ? result : Collections.emptySet();
    }

    /**
     * Performs an autocomplete search: for each token prefix in the query, finds all
     * completed tokens via the TST, collects matching addresses, intersects across tokens,
     * sorts results, and returns up to maxSuggestions.
     *
     * @param query          space-delimited prefix query
     * @param maxSuggestions maximum number of suggestions to return (<=0 means unlimited)
     * @return list of matching Addresses, sorted naturally, limited to maxSuggestions
     *
     * Worst-Case Runtime: O(Q * L + Q * A + R) => O(Q * A)
     *
     *         Worst-Case Memory Complexity: O(U * (T + A))
     *
     *         U = Number of unique tokens
     *         Q = Number of tokens in the query.
     *         L = Average prefix length.
     *         A = Average size of address sets.
     */
    public List<Address> autoCompleteSearch(String query, int maxSuggestions) {
        List<byte[]> queryTokens = StringDictionary.split(query);
        Set<Address> resultSet = null;

        for (byte[] token : queryTokens) {
            List<byte[]> completedTokens = tst.autocomplete(token, 5000);

            Set<Address> addressesForToken = new HashSet<>();
            for (byte[] completedToken : completedTokens) {
                Set<Address> addresses = tokenMap.get(completedToken);
                if (addresses != null) {
                    addressesForToken.addAll(addresses);
                }
            }

            if (addressesForToken.isEmpty()) {
                return Collections.emptyList();
            }

            if (resultSet == null) {
                resultSet = new HashSet<>(addressesForToken);
            } else {
                resultSet.retainAll(addressesForToken);
            }

            if (resultSet.isEmpty()) {
                return Collections.emptyList();
            }
        }

        List<Address> resultList = new ArrayList<>(resultSet != null ? resultSet : Collections.emptySet());
        Address[] resultListArray = resultList.toArray(new Address[0]);

        QuickSelect.select(resultListArray, 4, 0);
        resultList.clear();
        if (maxSuggestions > 0 && resultListArray.length > maxSuggestions) {
            resultList.addAll(Arrays.asList(resultListArray).subList(0, maxSuggestions));
        } else if(maxSuggestions > 0) {
            resultList.addAll(Arrays.asList(resultListArray));
        }

        resultList.sort(Comparator.naturalOrder());


        return resultList;
    }
}
