package com.mapofdenmark;

import com.mapofdenmark.Model.Elements.AddressNode;
import com.mapofdenmark.Model.Elements.AdressNode;
import com.mapofdenmark.Model.searchComparator;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class SearchBar {
    public ArrayList<AddressNode> sortedAddresses;
    private ListView<String> listView = new ListView<>();
    private TextField searchField = new TextField();


    public SearchBar(ArrayList<AddressNode> sortedAddresses){
        this.sortedAddresses = sortedAddresses;
        searchField.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));

        listView.setVisible(false);
        listView.setManaged(false);
    }

    private void updateSearchResults(String input){
        if (input.isEmpty()) {
            listView.getItems().clear();
            listView.setVisible(false);
            listView.setManaged(false);
            return;
        }


        int index = Collections.binarySearch(sortedAddresses, input, new searchComparator());
        if (index < 0) index = -(index + 1); // Convert negative index to insertion point

        // Collect first 10 matching results
        List<String> results = sortedAddresses.stream()
                .skip(index)
                .map(AddressNode::getAddress)
                .filter(address -> address.toLowerCase().startsWith(input.toLowerCase()))
                .limit(5)
                .collect(Collectors.toList());

        listView.getItems().setAll(results);

        listView.setVisible(true);
        listView.setManaged(true);

    }
    public VBox getSearchBar() {
        return new VBox(5, searchField, listView);
    }



}