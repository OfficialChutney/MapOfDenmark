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
 * A UI component that offers address autocomplete using an inverted index.
 * It ties together a text field for input, a list view for suggestions,
 * and a container that adapts its size as needed.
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
     * Sets up the search bar by binding the input field, suggestion list,
     * and container. Initially hides the suggestion list.
     *
     * @param searchField the text field for typing queries
     * @param listView    the list view showing autocomplete suggestions
     * @param container   the layout container wrapping these controls
     */
    public SearchBar(TextField searchField, ListView<Address> listView, VBox container) {
        this.searchField = searchField;
        this.listView = listView;
        this.container = container;
        isSearching = false;
        hideList();
    }

    /**
     * Updates the suggestion list based on search results.
     * If the list of addresses is empty, hides the view;
     * otherwise populates and displays it.
     *
     * @param results the matching addresses to show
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
     * Reveals the suggestion list and expands the container
     * so that the user can see and click on matching entries.
     */
    private void showList() {
        listView.setVisible(true);
        listView.setManaged(true);
        listView.setMouseTransparent(false);
        listView.setPickOnBounds(true);
        container.setPrefHeight(170.0);
    }

    /**
     * Hides the suggestion list and restores the container
     * to its default (collapsed) height.
     */
    public void hideList() {
            listView.setVisible(false);
            listView.setManaged(false);
            listView.setMouseTransparent(true);
            listView.setPickOnBounds(false);
            container.setPrefHeight(45.0);
    }

    /**
     * Returns the address most recently chosen by the user,
     * or null if none has been picked yet.
     *
     * @return the selected Address or null
     */
    public Address getSelectedAddress() {
        return selectedAddress;
    }

    /**
     * Handles a click or selection event on the suggestion list.
     * Grabs the chosen address, updates the text field, and hides the list.
     */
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

    /**
     * Returns true if the given text exactly matches the selected address,
     * ignoring case differences.
     *
     * @param s the string to compare
     * @return true when it matches the chosen address
     */
    public boolean isSame(String s) {
        if(selectedAddress == null) {
            return false;
        }
        return s.equalsIgnoreCase(selectedAddress.toString());
    }
}
