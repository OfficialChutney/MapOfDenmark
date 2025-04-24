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
    public Address selectedAddress;
    private ListView<Address> listView;
    private TextField searchField;
    private InvertedIndexWithTST invertedIndexMap;
    private VBox VBox;

    public SearchBar(InvertedIndexWithTST invertedIndexMap, TextField searchField, ListView<Address> listView, VBox VBox) {
        this.searchField = searchField;
        this.listView = listView;
        this.invertedIndexMap = invertedIndexMap;
        this.VBox = VBox;



        searchField.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));

        searchField.setPromptText(" \uD83D\uDD0D Search address...");
        searchField.setStyle("-fx-prompt-text-fill: gray;");

        listView.setVisible(false);
        listView.setPickOnBounds(false);
        listView.setMouseTransparent(true);
        listView.setManaged(false);
        VBox.setPrefHeight(45.0);

    }

    private void updateSearchResults(String input){
        listView.getItems().clear();
        if (input.isEmpty()) {
            selectedAddress = null;
            listView.setVisible(false);
            listView.setPickOnBounds(false);
            listView.setMouseTransparent(true);
            listView.setManaged(false);
            VBox.setPrefHeight(45.0);
            return;
        }



        // Collect first 10 matching results
        List<Address> results = invertedIndexMap.autoCompleteSearch(removeCommas(input), 5);

        for (Address address : results) {
            listView.getItems().add(address);
        }

        listView.setVisible(true);
        listView.setPickOnBounds(true);
        listView.setMouseTransparent(false);
        listView.setManaged(true);
        VBox.setPrefHeight(170.0);


        // Håndter valg af et søgeresultat
        listView.setOnMouseClicked(event -> {
            selectedAddress = listView.getSelectionModel().getSelectedItem();
            if (selectedAddress != null) {
                searchField.setText(selectedAddress.toString());
                listView.setVisible(false);
                listView.setPickOnBounds(false);
                listView.setMouseTransparent(true);
                VBox.setPrefHeight(45.0);

            }
        });

    }


    public String removeCommas(String input) {
        if (input == null) {
            return null;
        }
        return input.replace(",", "");
    }

    public Address getSelectedAddress() {
        return selectedAddress;
    }
}

