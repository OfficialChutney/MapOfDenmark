package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.application.Platform;

import java.util.List;

/**
 * A UI component that provides address autocomplete functionality.
 * <p>
 * It listens to user input in a TextField and shows a ListView of suggested addresses
 * based on an inverted index search. Suggestions are displayed or hidden based on focus
 * and input length, and a selection from the list updates the search field and notifies a MapView.
 */
public class SearchBar {

    /**
     * The address selected by the user from the suggestion list.
     */
    public Address selectedAddress;

    private final ListView<Address> listView;
    private final TextField searchField;
    private final InvertedIndexWithTST invertedIndexMap;
    private final VBox container;

    /**
     * Constructs a SearchBar with the given search index, input field, suggestion list, and container.
     *
     * @param invertedIndexMap the search index used for autocomplete queries
     * @param searchField      the TextField into which the user types their query
     * @param listView         the ListView that displays autocomplete suggestions
     * @param container        the VBox wrapping the search field and suggestion list
     */
    public SearchBar(InvertedIndexWithTST invertedIndexMap, TextField searchField, ListView<Address> listView, VBox container) {
        this.searchField = searchField;
        this.listView = listView;
        this.invertedIndexMap = invertedIndexMap;
        this.container = container;

        hideList();

        searchField.textProperty().addListener((obs, oldText, newText) ->
                updateSearchResults(newText)
        );

        searchField.setOnMouseClicked(e -> {
            if (!listView.getItems().isEmpty()) {
                showList();
            }
        });

        searchField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                // Vent til fokus‐ændringen er “fuldført”
                Platform.runLater(() -> {
                    if (!listView.isFocused()) {
                        hideList();
                    }
                });
            }
        });

        listView.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                hideList();
            }
        });

        listView.setOnMouseClicked(event -> {
            handleSelection();
            System.out.println("clicked");
        });

        listView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                handleSelection();
            }
        });

        searchField.setPromptText(" 🔍 Search address...");
        searchField.setStyle("-fx-prompt-text-fill: gray;");
    }

    /**
     * Performs an autocomplete search based on the current input and updates the suggestion list.
     * <p>
     * Suggestions are only fetched for inputs of length 2 or more. If no suggestions are found,
     * the list is hidden; otherwise it is populated and shown.
     *
     * @param input the current text input from the search field
     */
    private void updateSearchResults(String input) {
        listView.getItems().clear();

        if (input.length() < 2) {
            // Do not suggest for short input
            return;
        }

        List<Address> results = invertedIndexMap.autoCompleteSearch(removeCommas(input), 5);
        if (results.isEmpty()) {
            hideList();
            return;
        }

        listView.getItems().setAll(results);
        // Automatically show the list when there are results
        showList();

        // Tryk Enter på tastatur
        listView.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ENTER -> handleSelection();
            }
        });
    }

    /**
     * Makes the suggestion list visible and adjusts the container height to fit it.
     */
    private void showList() {
        listView.setVisible(true);
        listView.setManaged(true);
        listView.setMouseTransparent(false);
        listView.setPickOnBounds(true);
        container.setPrefHeight(170.0);


    }

    /**
     * Hides the suggestion list and resets the container height to its default.
     */
    private void hideList() {
            listView.setVisible(false);
            listView.setManaged(false);
            listView.setMouseTransparent(true);
            listView.setPickOnBounds(false);
            container.setPrefHeight(45.0);
    }

    /**
     * Removes all commas from the input string to normalize search terms.
     *
     * @param input the string to sanitize
     * @return a new string without commas, or null if the input was null
     */
    public String removeCommas(String input) {
        return (input == null) ? null : input.replace(",", "");
    }

    /**
     * Returns the last address selected by the user from the suggestion list.
     *
     * @return the selected Address, or null if none has been selected
     */
    public Address getSelectedAddress() {
        return selectedAddress;
    }
    private void handleSelection() {
        System.out.println("Clicked on ListView");
        System.out.println("Visible: " + listView.isVisible());
        System.out.println("MouseTransparent: " + listView.isMouseTransparent());
        System.out.println("Items: " + listView.getItems().size());

        Address addr = listView.getSelectionModel().getSelectedItem();
        if (addr == null) {
            System.out.println("Ingen adresse valgt – klik måske ikke direkte på et item?");
        }
        System.out.println(addr.toString());
        if (addr != null) {
            selectedAddress = addr;
            searchField.setText(addr.toString());
            MapView.tempAdd(addr);

            hideList();
        }
    }
}
