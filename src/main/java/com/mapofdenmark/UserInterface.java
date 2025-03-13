package com.mapofdenmark;

import com.mapofdenmark.Model.Elements.AddressNode;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import org.controlsfx.control.SearchableComboBox;

import java.util.ArrayList;

public class UserInterface {
    public VBox getToolbar() {
        VBox toolbar = new VBox(10); // 10px spacing
        toolbar.setStyle("-fx-background-color: #2c3e50; -fx-padding: 10; -fx-min-width: 200px;");

        // Label
        Label title = new Label("Map of Denmark");
        title.setStyle("-fx-text-fill: white; -fx-font-size: 16px;");

        // SeachBar
        ArrayList<AddressNode> testList = new ArrayList<>();
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 1, 4330));
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 2, 4330));
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 3, 4330));
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 4, 4330));
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 5, 4330));
        testList.add(new AddressNode("Tjørneager", "Hvalsø", "Hvalsø", "Hvalsø", 6, 4330));
        SearchBar searchBar = new SearchBar(testList);


        toolbar.getChildren().addAll(title, searchBar.getSearchBar());
        return toolbar;
    }
}

