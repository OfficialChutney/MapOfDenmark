package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.searchEngine.SearchComparator;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SearchBar {
    public ArrayList<Address> sortedAddresses;
    public String selectedAddress;
    private ListView<String> listView = new ListView<>();
    private TextField searchField = new TextField();


    public SearchBar(){
        this.sortedAddresses = ContentWrapper.getAddresses();
        searchField.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));

        searchField.setPromptText(" \uD83D\uDD0D Search address...");
        searchField.setPrefHeight(30);
        searchField.setStyle("-fx-prompt-text-fill: gray;");

        listView.setPrefHeight(150);
        listView.setMaxHeight(118);
        listView.setMinHeight(50);
        listView.setPrefWidth(100);

        listView.setVisible(false);
        listView.setManaged(false);
    }

    private void updateSearchResults(String input){
        if (input.isEmpty()) {
            listView.getItems().clear();
            selectedAddress = null;
            listView.setVisible(false);
            listView.setManaged(false);
            return;
        }

        int index = Collections.binarySearch(sortedAddresses, input, new SearchComparator());
        if (index < 0) index = -(index + 1); // Convert negative index to insertion point

        // Collect first 10 matching results
        List<String> results = sortedAddresses.stream()
                .skip(index)
                .map(Address::getAddress)
                .filter(address -> address.toLowerCase().startsWith(input.toLowerCase()))
                .limit(5)
                .collect(Collectors.toList());

        listView.getItems().setAll(results);

        listView.setVisible(true);
        listView.setManaged(true);

        // H�ndter valg af et s�geresultat
        listView.setOnMouseClicked(event -> {
            selectedAddress = listView.getSelectionModel().getSelectedItem();
            if (selectedAddress != null) {
                searchField.setText(selectedAddress);
                listView.setVisible(false);
            }
        });


    }



    public VBox getSearchBar() {
        return new VBox(5, searchField, listView);
    }


}