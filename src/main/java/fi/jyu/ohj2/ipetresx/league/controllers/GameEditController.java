
package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.Item;
import fi.jyu.ohj2.ipetresx.league.Models.ItemCollection;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonItemRepository;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.nio.file.Path;
import java.net.URL;
import java.util.ResourceBundle;

public class GameEditController implements Initializable {

    @FXML
    private MenuButton roleMenuButton;

    @FXML
    private MenuButton championMenuButton;

    @FXML
    private MenuButton matchupMenuButton;

    @FXML
    private MenuButton itemMenuButton;

    @FXML
    private ListView<Item> itemListView;

    private ItemCollection itemCollection = new ItemCollection();
    private Item selectedItem;

    @FXML
    private TextField killsField;

    @FXML
    private TextField deathsField;

    @FXML
    private TextField assistsField;

    @FXML
    private Button addItemButton;

    @FXML
    private Button removeItemButton;

    @FXML
    private Button confirmButton;

    @FXML
    private Button exitButton;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        JsonItemRepository repository =
                new JsonItemRepository(Path.of(
                        "src/main/java/fi/jyu/ohj2/ipetresx/league/Data/items.json"
                ));

        itemCollection.load(repository);

        for (Item item : itemCollection.getItems()) {

            MenuItem menuItem = new MenuItem(item.getName());

            menuItem.setOnAction(event -> {
                selectedItem = item;
                itemMenuButton.setText(item.getName());
            });

            itemMenuButton.getItems().add(menuItem);
        }

        addItemButton.setOnAction(event -> addItem());
        removeItemButton.setOnAction(event -> removeItem());
    }


    private void addItem() {

        if (selectedItem == null) {
            return;
        }

        itemListView.getItems().add(selectedItem);
    }


    private void removeItem() {

        Item selected = itemListView.getSelectionModel().getSelectedItem();

        if (selected != null) {
            itemListView.getItems().remove(selected);
        }
    }
}
