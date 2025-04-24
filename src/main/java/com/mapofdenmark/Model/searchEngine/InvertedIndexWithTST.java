package com.mapofdenmark.Model.searchEngine;

import com.mapofdenmark.Model.Elements.Address;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class InvertedIndexWithTST implements Serializable {
    @Serial
    private static final long serialVersionUID = 3820720795947683801L;

    private Map<String, Set<Address>> tokenMap;
    private TernarySearchTree tst;

    public InvertedIndexWithTST() {
        tokenMap = new HashMap<>();
        tst = new TernarySearchTree();
    }

    public void addAddress(Address address) {
        Set<String> tokens = tokenize(address);
        for (String token : tokens) {
            String lowerToken = token.toLowerCase();
            tokenMap.computeIfAbsent(lowerToken, k -> new HashSet<>()).add(address);
            tst.insert(lowerToken);
        }
    }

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
           if (address.getPostalCode() != null) {
               tokens.add(address.getPostalCode());
           }

        return tokens;
    }

    public Set<Address> get(String query) {
        String[] queryTokens = query.split("\\s+");
        Set<Address> result = null;

        for (String token : queryTokens) {
            Set<Address> addressesForToken = tokenMap.get(token.toLowerCase());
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

    public List<Address> autoCompleteSearch(String query, int maxSuggestions) {
        String[] queryTokens = query.split("\\s+");
        Set<Address> resultSet = null;

        for (String token : queryTokens) {
            List<String> completedTokens = tst.autocomplete(token.toLowerCase(), 10000);

            Set<Address> addressesForToken = new HashSet<>();
            for (String completedToken : completedTokens) {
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
        resultList.sort(Comparator.naturalOrder());
        if (maxSuggestions > 0 && resultList.size() > maxSuggestions) {
            resultList = resultList.subList(0, maxSuggestions);
        }
        return resultList;
    }

}
