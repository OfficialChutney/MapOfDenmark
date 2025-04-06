package com.mapofdenmark.Model.searchEngine;

import com.mapofdenmark.Model.Elements.Address;

import java.util.*;

// Combined InvertedIndex and TST for Address Auto-Completion with Validation
public class InvertedIndexWithTST {
    // Map tokens (in lowercase) to the set of addresses that contain the token.
    private Map<String, Set<Address>> tokenMap;
    // TST for fast prefix-based token lookup.
    private TernarySearchTree tst;

    public InvertedIndexWithTST() {
        tokenMap = new HashMap<>();
        tst = new TernarySearchTree();
    }

    /**
     * Adds an address to both the inverted index and the TST.
     *
     * @param address the Address object to add.
     */
    public void addAddress(Address address) {
        Set<String> tokens = tokenize(address);
        for (String token : tokens) {
            String lowerToken = token.toLowerCase();
            // Update the inverted index mapping.
            tokenMap.computeIfAbsent(lowerToken, k -> new HashSet<>()).add(address);
            // Insert the token into the TST. We provide a dummy location since our TST expects one.
            tst.insert(lowerToken);
        }
    }

    /**
     * Tokenizes an address into its components (city, street, house number).
     *
     * @param address the Address to tokenize.
     * @return a set of tokens.
     */
    private Set<String> tokenize(Address address) {
           Set<String> tokens = new HashSet<>();
           if (address.getCity() != null) {
               tokens.addAll(Arrays.asList(address.getCity().split("\\s+")));
           }
           if (address.getStreet() != null) {
               tokens.addAll(Arrays.asList(address.getStreet().split("\\s+")));
           }
           if (address.getHouseNumber() != null) {
               tokens.add(address.getHouseNumber());
           }

        return tokens;
    }

    /**
     * Searches for addresses that contain all tokens in the query.
     *
     * @param query the query string (tokens separated by whitespace).
     * @return a set of addresses that match all tokens.
     */
    public Set<Address> get(String query) {
        String[] queryTokens = query.split("\\s+");
        Set<Address> result = null;

        for (String token : queryTokens) {
            Set<Address> addressesForToken = tokenMap.get(token.toLowerCase());
            if (addressesForToken == null) {
                // If any token isn't found, no address can match the full query.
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

    public List<Address> autoCompleteSearch(String query, int maxSuggestions) {
        String[] queryTokens = query.split("\\s+");
        Set<Address> resultSet = null;

        for (String token : queryTokens) {
            // Use TST to autocomplete the token into up to `maxSuggestions` full tokens
            List<String> completedTokens = tst.autocomplete(token.toLowerCase(), maxSuggestions);

            // Collect all addresses for these completed tokens
            Set<Address> addressesForToken = new HashSet<>();
            for (String completedToken : completedTokens) {
                Set<Address> addresses = tokenMap.get(completedToken);
                if (addresses != null) {
                    addressesForToken.addAll(addresses);
                }
            }

            // If no addresses found for this token, return empty result
            if (addressesForToken.isEmpty()) {
                return Collections.emptyList();
            }

            // Intersect with previous results
            if (resultSet == null) {
                resultSet = new HashSet<>(addressesForToken);
            } else {
                resultSet.retainAll(addressesForToken);
            }

            // Early exit if intersection becomes empty
            if (resultSet.isEmpty()) {
                return Collections.emptyList();
            }
        }

        // Convert the result set to a list (truncated to `maxSuggestions` if needed)
        List<Address> resultList = new ArrayList<>(resultSet != null ? resultSet : Collections.emptySet());
        if (maxSuggestions > 0 && resultList.size() > maxSuggestions) {
            resultList = resultList.subList(0, maxSuggestions);
        }
        return resultList;
    }

}
