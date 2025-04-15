package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.Parsing.ContentWrapper;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import com.mapofdenmark.Model.searchEngine.SearchComparator;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class SearchBar {
    public String selectedAddress;
    private ListView<String> listView = new ListView<>();
    private TextField searchField = new TextField();
    private InvertedIndexWithTST invertedIndexMap;

    public SearchBar(InvertedIndexWithTST invertedIndexMap){
        this.invertedIndexMap = invertedIndexMap;
        searchField.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));

        searchField.setPromptText(" \uD83D\uDD0D Search address...");
        searchField.setPrefHeight(30);
        searchField.setStyle("-fx-prompt-text-fill: gray;");

        listView.setPrefHeight(130);
        listView.setMaxHeight(130);
        listView.setMinHeight(50);
        listView.setPrefWidth(120);

        listView.setVisible(false);
        listView.setManaged(false);
    }

    private void updateSearchResults(String input){
        listView.getItems().clear();
        if (input.isEmpty()) {
            selectedAddress = null;
            listView.setVisible(false);
            listView.setManaged(false);
            return;
        }



        // Collect first 10 matching results
        List<Address> results = invertedIndexMap.autoCompleteSearch(removeCommas(input), 5);

        for (Address address : results) {
            listView.getItems().add(address.toString());
        }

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


    public String removeCommas(String input) {
        if (input == null) {
            return null;
        }
        return input.replace(",", "");
    }


}

