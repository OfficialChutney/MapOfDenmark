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
    private final VBox container;
    private boolean isSearching;

    /**
     * Constructs a SearchBar with the given search index, input field, suggestion list, and container.
     *
     * @param searchField      the TextField into which the user types their query
     * @param listView         the ListView that displays autocomplete suggestions
     * @param container        the VBox wrapping the search field and suggestion list
     */
    public SearchBar(TextField searchField, ListView<Address> listView, VBox container) {
        this.searchField = searchField;
        this.listView = listView;
        this.container = container;
        isSearching = false;
        hideList();
    }

    /**
     * Performs an autocomplete search based on the current input and updates the suggestion list.
     * <p>
     * Suggestions are only fetched for inputs of length 2 or more. If no suggestions are found,
     * the list is hidden; otherwise it is populated and shown.
     *
     */
    public void updateSearchResults(List<Address> results) {
        listView.getItems().clear();

        if (results.isEmpty()) {
            hideList();
            return;
        }

        listView.getItems().setAll(results);
        // Automatically show the list when there are results
        showList();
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
    public void hideList() {
            listView.setVisible(false);
            listView.setManaged(false);
            listView.setMouseTransparent(true);
            listView.setPickOnBounds(false);
            container.setPrefHeight(45.0);
    }

    /**
     * Returns the last address selected by the user from the suggestion list.
     *
     * @return the selected Address, or null if none has been selected
     */
    public Address getSelectedAddress() {
        return selectedAddress;
    }
    public void handleSelection() {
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
            hideList();
        }
    }

    public ListView<Address> getListView() {
        return listView;
    }

    public TextField getSearchField() {
        return searchField;
    }

    public boolean isSearching() {
        return isSearching;
    }

    public void setSearching(boolean searching) {
        isSearching = searching;
    }

    public boolean isSame(String s) {
        if(selectedAddress == null) {
            return false;
        }
        return s.equalsIgnoreCase(selectedAddress.toString());
    }
}
