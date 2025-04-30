package com.mapofdenmark.View;

import com.mapofdenmark.Model.Elements.Address;
import com.mapofdenmark.Model.searchEngine.InvertedIndexWithTST;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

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
    public SearchBar(InvertedIndexWithTST invertedIndexMap,
                     TextField searchField,
                     ListView<Address> listView,
                     VBox container) {
        this.searchField      = searchField;
        this.listView         = listView;
        this.invertedIndexMap = invertedIndexMap;
        this.container        = container;

        // Start with the suggestion list hidden
        hideList();

        // Update suggestions as the user types
        searchField.textProperty().addListener((obs, oldText, newText) -> updateSearchResults(newText));

        // Show suggestions when the field is clicked, if there are items
        searchField.setOnMouseClicked(e -> {
            if (!listView.getItems().isEmpty()) {
                showList();
            }
        });

        // Hide suggestions when the field loses focus
        searchField.focusedProperty().addListener((obs, wasFocused, isNowFocused) -> {
            if (!isNowFocused) {
                hideList();
            }
        });

        searchField.setPromptText(" 🔍 Search address...");
        searchField.setStyle("-fx-prompt-text-fill: gray;");
    }

    /**
     * Performs an autocomplete search based on the current input and updates the suggestion list.
     * <p>
     * Suggestions are only fetched for inputs of length 3 or more. If no suggestions are found,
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

        // Handle user selection from the suggestion list
        listView.setOnMouseClicked(event -> {
            Address addr = listView.getSelectionModel().getSelectedItem();
            if (addr != null) {
                selectedAddress = addr;
                MapView.tempAdd(addr);
                searchField.setText(addr.toString());
                hideList();
            }
        });
    }

    /**
     * Makes the suggestion list visible and adjusts the container height to fit it.
     */
    private void showList() {
        listView.setVisible(true);
        listView.setManaged(true);
        container.setPrefHeight(170.0);
    }

    /**
     * Hides the suggestion list and resets the container height to its default.
     */
    private void hideList() {
        listView.setVisible(false);
        listView.setManaged(false);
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
}
