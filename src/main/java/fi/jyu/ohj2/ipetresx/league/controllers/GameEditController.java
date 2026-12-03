package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonItemRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonChampionRepository;

import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class GameEditController implements Initializable {
    @FXML
    private MenuButton roleMenuButton, championMenuButton, matchupMenuButton, itemMenuButton;

    @FXML
    private ListView<Item> itemListView;

    private final List<Item> itemCollection = new ArrayList<>();
    private final List<Champion> championCollection = new ArrayList<>();

    private final ObservableList<Item> myItems = FXCollections.observableArrayList();

    private Item selectedItem;

    private final ObjectProperty<Champion> selectedMatchup = new SimpleObjectProperty<>();
    private final ObjectProperty<Champion> selectedChampion = new SimpleObjectProperty<>();
    private final ObjectProperty<Role> selectedRole = new SimpleObjectProperty<>();

    private Game game;

    @FXML
    private TextField killsField, deathsField, assistsField;

    @FXML
    private Label warningText;

    private BooleanProperty confirmed;

    @FXML
    private Button addItemButton, removeItemButton, confirmButton, exitButton;

    @FXML
    private RadioButton winRadioButton, lossRadioButton;

    @FXML
    private ImageView roleImage, championImage, matchupImage;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        JsonItemRepository.loadItems(itemCollection);
        JsonChampionRepository.loadChampions(championCollection);

        for (Item item : itemCollection) {
            MenuItem menuItem = new MenuItem(item.getName());

            menuItem.setOnAction(event -> {
                selectedItem = item;
                addItemButton.setDisable(false);
                itemMenuButton.setText(item.getName());
            });

            itemMenuButton.getItems().add(menuItem);
        }
        for (Role role : Role.values()) {
            MenuItem menuItem = new MenuItem(role.toString());

            menuItem.setOnAction(event -> {
                selectedRole.setValue(role);
            });

            roleMenuButton.getItems().add(menuItem);
        }

        // Champion menu
        for (Champion champion : championCollection) {
            MenuItem championItem = new MenuItem(champion.getName());

            championItem.setOnAction(event -> {
                selectedChampion.setValue(champion);
            });
            championMenuButton.getItems().add(championItem);
        }

        // Matchup menu
        for (Champion champion : championCollection) {
            MenuItem matchupItem = new MenuItem(champion.getName());

            matchupItem.setOnAction(event -> {
                selectedMatchup.setValue(champion);
            });

            matchupMenuButton.getItems().add(matchupItem);
        }

        addItemButton.setOnAction(event -> addItem());
        removeItemButton.setOnAction(event -> removeItem());
        confirmButton.setOnAction(event -> confirmGame());
        exitButton.setOnAction(event -> closeWindow());

        confirmButton.requestFocus();
        addItemButton.setDisable(true);

        warningText.setManaged(false);
        warningText.setStyle("-fx-text-fill : red; -fx-font-weight : bold");
        warningText.setMouseTransparent(true);
        warningText.setMaxWidth(400);

        initializeItemList();

        selectedRole.addListener(event -> {
            roleImage.setImage(Role.getRoleIcon(selectedRole.getValue()));
            roleMenuButton.setText(selectedRole.getValue().toString());
        });

        selectedMatchup.addListener(event ->{
            matchupImage.setImage(Champion.getChampionIcon(selectedMatchup.getValue().getName()));
            matchupMenuButton.setText(selectedMatchup.getValue().getName());
        });

        selectedChampion.addListener(event ->{
            championImage.setImage(Champion.getChampionIcon(selectedChampion.getValue().getName()));
            championMenuButton.setText(selectedChampion.getValue().getName());
        });
    }

    private void initializeItemList(){
        itemListView.setItems(myItems);
        itemListView.setCellFactory(Item.displayItemList().getCellFactory());
        itemListView.setEditable(false);
        itemListView.setPrefWidth(260);
        itemListView.setMaxHeight(50);
        removeItemButton.disableProperty().bind(itemListView.getSelectionModel().selectedItemProperty().isNull());
    }

    public void setGame(Game game, BooleanProperty confirmed) {
        this.game = game;
        this.confirmed = confirmed;
        if(game.getChampion() != null) {
            winRadioButton.setSelected(game.getWon());
            lossRadioButton.setSelected(!game.getWon());
        }
        killsField.setText(String.format("%d", game.getKills()));
        deathsField.setText(String.format("%d", game.getDeaths()));
        assistsField.setText(String.format("%d", game.getAssists()));
        if(!game.getItems().isEmpty())
            myItems.addAll(game.getItems());
        selectedChampion.setValue(game.getChampion());
        selectedRole.setValue(game.getRole());
        selectedMatchup.setValue(game.getMatchup());
    }

    private void addItem() {
        if (selectedItem == null)
            return;
        if(myItems.size() == 6) {
            warn("Can't have more than 6 items !");
            return;
        }
        if(selectedItem.getUniqueness() != null) {
            if (selectedItem.getUniqueness().equals(Unique.Unique) && myItems.contains(selectedItem)) {
                warn("Can't have the same unique item twice !");
                return;
            }
            else
            if(!selectedItem.getUniqueness().equals(Unique.Unique)){
                for (Item item : myItems) {
                    if (item.getUniqueness() != null && item.getUniqueness().equals(selectedItem.getUniqueness())) {
                        warn(String.format("Can't have more than 1 %s item !", selectedItem.getUniqueness().toString()));
                        return;
                    }
                }
            }
        }
        myItems.add(selectedItem);
    }

    private void removeItem() {
        Item selected = itemListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            itemListView.getItems().remove(selected);
        }
    }
    private void confirmGame() {
        if (selectedChampion.getValue() == null) {
            warn("No champion selected !");
            return;
        }
        if(selectedMatchup.getValue() == null) {
            warn("No matchup selected !");
            return;
        }
        if(selectedRole.getValue() == null){
            warn("No role selected !");
            return;
        }
        if(!winRadioButton.isSelected() && !lossRadioButton.isSelected()){
            warn("No result selected !");
            return;
        }
        if(myItems.isEmpty()){
            warn("No items selected !");
            return;
        }

        try {
            int kills = Integer.parseInt(killsField.getText());
            int deaths = Integer.parseInt(deathsField.getText());
            int assists = Integer.parseInt(assistsField.getText());

            boolean won = winRadioButton.isSelected();
            game.setChampion(selectedChampion.getValue());
            game.setMatchup(selectedMatchup.getValue());
            game.setKills(kills);
            game.setDeaths(deaths);
            game.setAssists(assists);
            game.setRole(selectedRole.getValue());
            game.setItems(itemListView.getItems());
            game.setWon(won);
            confirmed.setValue(true);
            closeWindow();
        } catch (NumberFormatException e) {
            warn("KDA must contain numbers ! ");
        }
    }

    private void warn(String text){
        warningText.setText(text);
        warningText.setManaged(true);
        warningText.setVisible(true);
    }

    private void closeWindow(){
        Scene scene = (Scene) roleMenuButton.getScene();
        Stage window = (Stage) scene.getWindow();
        window.close();
    }
}
