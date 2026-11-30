package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.Item;
import fi.jyu.ohj2.ipetresx.league.Models.Role;
import fi.jyu.ohj2.ipetresx.league.Models.Game;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonItemRepository;
import fi.jyu.ohj2.ipetresx.league.Models.Champion;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonChampionRepository;
import fi.jyu.ohj2.ipetresx.league.Models.GameCollection;

import fi.jyu.ohj2.ipetresx.league.persistance.RepositoryException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import java.nio.file.Path;
import java.net.URL;
import java.util.ResourceBundle;

public class GameEditController implements Initializable {
    @FXML
    private MenuButton roleMenuButton, championMenuButton, matchupMenuButton, itemMenuButton;

    @FXML
    private ListView<Item> itemListView;

    private final ObservableList<Item> itemCollection = FXCollections.observableArrayList();
    private Item selectedItem;

    private final ObservableList<Champion> championCollection = FXCollections.observableArrayList();
    private Champion selectedChampion;

    private Role selectedRole;

    private Champion selectedMatchup;

    private GameCollection gameCollection;

    @FXML
    private TextField killsField, deathsField, assistsField;

    @FXML
    private Button addItemButton, removeItemButton, confirmButton, exitButton;

    @FXML
    private RadioButton winRadioButton, lossRadioButton;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        loadItems();
        loadChampions();

        for (Item item : itemCollection) {
            MenuItem menuItem = new MenuItem(item.getName());

            menuItem.setOnAction(event -> {
                selectedItem = item;
                itemMenuButton.setText(item.getName());
            });

            itemMenuButton.getItems().add(menuItem);
        }
        for (Role role : Role.values()) {
            MenuItem menuItem = new MenuItem(role.toString());

            menuItem.setOnAction(event -> {
                selectedRole = role;
                roleMenuButton.setText(role.toString());
            });

            roleMenuButton.getItems().add(menuItem);
        }

        for (Champion champion : championCollection) {
            MenuItem menuItem = new MenuItem(champion.getName());

            menuItem.setOnAction(event -> {
                selectedChampion = champion;
                championMenuButton.setText(champion.getName());
            });

            championMenuButton.getItems().add(menuItem);
        }

        for (Champion champion : championCollection) {
            MenuItem menuItem = new MenuItem(champion.getName());

            menuItem.setOnAction(event -> {
                selectedMatchup = champion;
                matchupMenuButton.setText(champion.getName());
            });

            matchupMenuButton.getItems().add(menuItem);
        }

        addItemButton.setOnAction(event -> addItem());
        removeItemButton.setOnAction(event -> removeItem());
        confirmButton.setOnAction(event -> confirmGame());
    }

    public void loadItems(){
        JsonItemRepository itemRepository = new JsonItemRepository(Path.of(
                "src/main/java/fi/jyu/ohj2/ipetresx/league/Data/items.json"
        ));

        try {
            itemRepository.load(itemCollection);
        } catch (RepositoryException e) {
            IO.println(e.getMessage());
        }
    }

    public void loadChampions(){
        JsonChampionRepository championRepository = new JsonChampionRepository(Path.of(
                "src/main/java/fi/jyu/ohj2/ipetresx/league/Data/champions.json"
        ));

        try {
            championRepository.load(championCollection);
        } catch (RepositoryException e) {
            IO.println(e.getMessage());
        };
    }

    public void setGameCollection(GameCollection gameCollection) {
        this.gameCollection = gameCollection;
    }

    private void addItem() {
        if (selectedItem == null) return;

        itemListView.getItems().add(selectedItem);
    }

    private void removeItem() {
        Item selected = itemListView.getSelectionModel().getSelectedItem();

        if (selected != null) {
            itemListView.getItems().remove(selected);
        }
    }
    private void confirmGame() {
        if (selectedChampion == null || selectedMatchup == null || selectedRole == null
                || (!winRadioButton.isSelected() && !lossRadioButton.isSelected())) {
            return;
        }

        try {
            int kills = Integer.parseInt(killsField.getText());
            int deaths = Integer.parseInt(deathsField.getText());
            int assists = Integer.parseInt(assistsField.getText());

            boolean won = winRadioButton.isSelected();

            Game game = new Game(
                    selectedChampion,
                    selectedMatchup,
                    kills,
                    deaths,
                    assists,
                    selectedRole,
                    itemListView.getItems(),
                    won
            );
            gameCollection.addGame(game);
        } catch (NumberFormatException e) {
            System.out.println("KDA must contain numbers.");
        }
    }
}
