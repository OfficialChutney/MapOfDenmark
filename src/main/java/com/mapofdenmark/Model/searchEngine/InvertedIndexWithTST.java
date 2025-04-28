package com.mapofdenmark.Model.searchEngine;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Parsing.StringDictionary;
import com.mapofdenmark.View.Controllers.LoadingController;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;

import java.io.Serial;
import java.io.Serializable;
import java.util.*;

public class InvertedIndexWithTST implements Serializable {
    @Serial
    private static final long serialVersionUID = 3820720795947683801L;

    private Object2ObjectOpenCustomHashMap<byte[], Set<Address>> tokenMap;
    private TernarySearchTree tst;

    public InvertedIndexWithTST(List<Address> addresses, LoadingController lc) {
        tokenMap = new Object2ObjectOpenCustomHashMap<>(new ByteArrayStrategy());
        tst = new TernarySearchTree();
        lc.updateInfoText("Adding addresses...", true);
        for (Address address: addresses) {
            addAddress(address);
        }
        lc.updateAddressOffset();

    }

    public void addAddress(Address address) {
        Set<byte[]> tokens = tokenize(address);
        for (byte[] token : tokens) {
            tokenMap.computeIfAbsent(token, k -> new HashSet<>()).add(address);
            tst.insert(token);
        }
    }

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
        resultList.sort(Comparator.naturalOrder());
        if (maxSuggestions > 0 && resultList.size() > maxSuggestions) {
            resultList = resultList.subList(0, maxSuggestions);
        }
        return resultList;
    }

}
