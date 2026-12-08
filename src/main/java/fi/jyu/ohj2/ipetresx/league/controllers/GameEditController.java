package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonItemRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonChampionRepository;

import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Side;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.MenuItem;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import org.w3c.dom.Text;

import java.net.URL;
import java.util.ResourceBundle;

public class GameEditController implements Initializable {
    @FXML
    private CustomMenuItem  championMenu, matchupMenu, itemMenu;

    @FXML
    private MenuButton roleMenuButton;

    @FXML
    private ListView<Item> myItemsListView;

    private final ObservableList<Item> itemCollection = FXCollections.observableArrayList();
    private final ObservableList<Champion> championCollection = FXCollections.observableArrayList();

    private final ObservableList<Item> myItems = FXCollections.observableArrayList();

    private Item selectedItem;

    private final ObjectProperty<Champion> selectedMatchup = new SimpleObjectProperty<>();
    private final ObjectProperty<Champion> selectedChampion = new SimpleObjectProperty<>();
    private final ObjectProperty<Role> selectedRole = new SimpleObjectProperty<>();

    private Game game;

    private final ListView<Champion> championsListView = new ListView<>();
    private final ListView<Champion> matchupsListView = new ListView<>();
    private final ListView<Item> itemsListView = new ListView<>();

    private final FilteredList<Champion> championFilter = new FilteredList<>(championCollection);
    private final FilteredList<Champion> matchupFilter = new FilteredList<>(championCollection);
    private final FilteredList<Item> itemFilter = new FilteredList<>(itemCollection);

    @FXML
    private TextField killsField, deathsField, assistsField, minutesField, secondsField;

    @FXML
    private Label warningText;

    private BooleanProperty confirmed;

    @FXML
    private Button addItemButton, removeItemButton, confirmButton, exitButton;

    @FXML
    private RadioButton winRadioButton, lossRadioButton;

    @FXML
    private ImageView roleImage, championImage, matchupImage;

    @FXML
    private TextField championSearchBar, matchupSearchBar, itemSearchBar;

    @FXML
    private ContextMenu championContextMenu, matchupContextMenu, itemContextMenu;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        JsonItemRepository.loadItems(itemCollection);
        JsonChampionRepository.loadChampions(championCollection);

        championImage.sceneProperty().addListener((thing, oldscene, newscene) ->{
            if(newscene != null){
                newscene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                    Node target = (Node) event.getTarget();
                    while(target != null) {
                        if(target == myItemsListView || target == removeItemButton)
                            return;
                        target = target.getParent();
                    }
                    myItemsListView.getSelectionModel().clearSelection();
                    confirmButton.requestFocus();
                });
            }
        });

        initializeItemSelection();
        initializeChampionSelection();
        initializeMatchupSelection();

        for (Role role : Role.values()) {
            MenuItem menuItem = new MenuItem(role.toString());

            menuItem.setOnAction(event -> {
                selectedRole.setValue(role);
            });

            roleMenuButton.getItems().add(menuItem);
        }

        addItemButton.setOnAction(event -> addItem());
        removeItemButton.setOnAction(event -> removeItem());
        confirmButton.setOnAction(event -> confirmGame());
        exitButton.setOnAction(event -> closeWindow());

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
            matchupSearchBar.setText(selectedMatchup.getValue().getName());
        });

        selectedChampion.addListener(event ->{
            championImage.setImage(Champion.getChampionIcon(selectedChampion.getValue().getName()));
            championSearchBar.setText(selectedChampion.getValue().getName());
        });

        killsField.lengthProperty().addListener(event ->{
            if(killsField.getLength() > 3){
                killsField.setText(killsField.getText().substring(0, 3));
            }
        });
        assistsField.lengthProperty().addListener(event ->{
            if(assistsField.getLength() > 3){
                assistsField.setText(assistsField.getText().substring(0, 3));
            }
        });
        deathsField.lengthProperty().addListener(event ->{
            if(deathsField.getLength() > 3){
                deathsField.setText(deathsField.getText().substring(0, 3));
            }
        });
        minutesField.lengthProperty().addListener(event -> {
            if(minutesField.getLength() > 3)
                minutesField.setText(minutesField.getText().substring(0, 3));
        });
        secondsField.lengthProperty().addListener(event -> {
            if(secondsField.getLength() > 2)
                secondsField.setText(secondsField.getText().substring(0, 2));
        });

        setupSearch(championSearchBar, championContextMenu, championsListView);
        setupSearch(matchupSearchBar, matchupContextMenu, matchupsListView);
        setupSearch(itemSearchBar, itemContextMenu, itemsListView);
        championSearchBar.focusedProperty().addListener((a, b, c) ->{
            if(!championSearchBar.isFocused() && selectedChampion.getValue() != null) {
                championSearchBar.setText(selectedChampion.getValue().getName());
                championContextMenu.hide();
            }
        });
        matchupSearchBar.focusedProperty().addListener((a, b, c) ->{
            if(!matchupSearchBar.isFocused() && selectedMatchup.getValue() != null) {
                matchupSearchBar.setText(selectedMatchup.getValue().getName());
                matchupContextMenu.hide();
            }
        });
        itemSearchBar.focusedProperty().addListener((a, b, c) ->{
            if(!itemSearchBar.isFocused() && selectedItem != null) {
                itemSearchBar.setText(selectedItem.getName());
                itemContextMenu.hide();
            }
        });
    }

    private void setupSearch(TextField searchBar, ContextMenu contextMenu, ListView<?> listView){
        searchBar.textProperty().addListener((a, b, c) ->{
            if(searchBar.getText().length() > 20)
                searchBar.setText(searchBar.getText().substring(0, 20));
            if(!contextMenu.isShowing())
                contextMenu.show(searchBar, Side.BOTTOM, 0, 0);
        });
        searchBar.setOnMouseClicked(event -> {
            if(!contextMenu.isShowing())
                contextMenu.show(searchBar, Side.BOTTOM, 0, 0);
        });
        contextMenu.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if(e.getCode() == KeyCode.ESCAPE){
                listView.getSelectionModel().clearSelection();
                searchBar.clear();
            }
            else if(e.getCode() == KeyCode.ENTER){
                listView.getSelectionModel().selectFirst();
            }
        });
    }

    private void initializeChampionSelection(){
        championsListView.setFixedCellSize(20);
        championsListView.setPrefHeight(20 * 10 + 2);
        championsListView.setPrefHeight(20 * 10 + 2);
        championFilter.predicateProperty().bind(championSearchBar.textProperty().map(text -> (champion ->
                champion.getName().toLowerCase().startsWith(text.toLowerCase()))));
        championsListView.setItems(championFilter);
        championMenu.setContent(championsListView);
        championMenu.setHideOnClick(false);
        championsListView.getSelectionModel().selectedItemProperty().addListener(event ->{
            Platform.runLater(() -> {
            Champion champion = championsListView.getSelectionModel().getSelectedItem();
            if(champion != null){
                selectedChampion.setValue(champion);
                championsListView.getSelectionModel().clearSelection();
            }});
        });
        championsListView.setCellFactory(cell -> new ListCell<>(){
            private final Label text = new Label();
            @Override
            protected void updateItem(Champion champion, boolean empty) {
                super.updateItem(champion, empty);
                if(champion == null || empty){
                    setGraphic(null);
                }
                else{
                    text.setText(champion.getName());
                    setGraphic(text);
                }
            }
        });
    }

    private void initializeMatchupSelection(){
        matchupsListView.setFixedCellSize(20);
        matchupsListView.setPrefHeight(20 * 10 + 2);
        matchupsListView.setPrefHeight(20 * 10 + 2);
        matchupFilter.predicateProperty().bind(matchupSearchBar.textProperty().map(text -> (champion ->
                champion.getName().toLowerCase().startsWith(text.toLowerCase()))));
        matchupsListView.setItems(matchupFilter);
        matchupMenu.setContent(matchupsListView);
        matchupMenu.setHideOnClick(false);
        matchupsListView.getSelectionModel().selectedItemProperty().addListener(event ->{
            Platform.runLater(() -> {
            Champion champion = matchupsListView.getSelectionModel().getSelectedItem();
            if(champion != null){
                selectedMatchup.setValue(champion);
            }});
        });
        matchupsListView.setCellFactory(championsListView.getCellFactory());
    }

    private void initializeItemSelection(){
        itemsListView.setFixedCellSize(20);
        itemsListView.setPrefHeight(20 * 10 + 2);
        itemsListView.setPrefHeight(20 * 10 + 2);
        itemFilter.predicateProperty().bind(itemSearchBar.textProperty().map(text -> (item ->
                item.getName().toLowerCase().startsWith(text.toLowerCase()))));
        itemsListView.setItems(itemFilter);
        itemMenu.setContent(itemsListView);
        itemMenu.setHideOnClick(false);
        itemsListView.getSelectionModel().selectedItemProperty().addListener(event -> {
            Platform.runLater(() -> {
            Item item = itemsListView.getSelectionModel().getSelectedItem();
            if(item != null){
                selectedItem = item;
                addItemButton.setDisable(false);
                itemSearchBar.setText(item.getName());
            }});
        });
        itemsListView.setCellFactory(cell -> new ListCell<>(){
            private final Label text = new Label();
            @Override
            protected void updateItem(Item item, boolean empty) {
                super.updateItem(item, empty);
                if(item == null || empty){
                    setGraphic(null);
                }
                else{
                    text.setText(item.getName());
                    setGraphic(text);
                }
            }
        });
    }

    private void initializeItemList(){
        myItemsListView.setItems(myItems);
        myItemsListView.setCellFactory(Item.displayItemList().getCellFactory());
        myItemsListView.setEditable(false);
        myItemsListView.setPrefWidth(260);
        myItemsListView.setMaxHeight(50);
        removeItemButton.disableProperty().bind(myItemsListView.getSelectionModel().selectedItemProperty().isNull());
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
        minutesField.setText(String.valueOf(game.getLength() / 60));
        secondsField.setText(String.valueOf(game.getLength() % 60));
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
                        warn(String.format("Can't have more than 1 %s item !", selectedItem.getUniqueness().toString().toLowerCase()));
                        return;
                    }
                }
            }
        }
        myItems.add(selectedItem);
    }

    private void removeItem() {
        Item selected = myItemsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            myItemsListView.getItems().remove(selected);
        }
    }
    private void confirmGame() {
        if(selectedRole.getValue() == null){
            warn("No role selected !");
            return;
        }
        if (selectedChampion.getValue() == null) {
            warn("No champion selected !");
            return;
        }
        if(myItems.isEmpty()){
            warn("No items selected !");
            return;
        }
        if(selectedMatchup.getValue() == null) {
            warn("No matchup selected !");
            return;
        }
        if(!winRadioButton.isSelected() && !lossRadioButton.isSelected()){
            warn("No result selected !");
            return;
        }

        int kills;
        int deaths;
        int assists;
        try {
            kills = Integer.parseInt(killsField.getText());
            deaths = Integer.parseInt(deathsField.getText());
            assists = Integer.parseInt(assistsField.getText());
        }
        catch (NumberFormatException e) {
            warn("KDA must contain whole numbers !");
            return;
        }
        if(kills < 0 || deaths < 0 || assists < 0) {
            warn("KDA can't contain negative numbers !");
            return;
        }

        int minutes;
        int seconds;
        try {
            minutes = Integer.parseInt(minutesField.getText());
            seconds = Integer.parseInt(secondsField.getText());
        }
        catch (NumberFormatException e) {
            warn("Time must contain whole numbers !");
            return;
        }
        if(minutes < 0 || seconds < 0) {
            warn("Time can't contain negative numbers !");
            return;
        }
        if(seconds > 59){
            warn("Seconds are not correct !");
            return;
        }
        boolean won = winRadioButton.isSelected();
        game.setChampion(selectedChampion.getValue());
        game.setMatchup(selectedMatchup.getValue());
        game.setKills(kills);
        game.setDeaths(deaths);
        game.setAssists(assists);
        game.setRole(selectedRole.getValue());
        game.setItems(myItemsListView.getItems());
        game.setWon(won);
        game.setLength(minutes * 60 + seconds);
        confirmed.setValue(true);
        closeWindow();
    }

    private void warn(String text){
        warningText.setText(text);
        warningText.setManaged(true);
        warningText.setVisible(true);
    }

    private void closeWindow(){
        Scene scene = championImage.getScene();
        Stage window = (Stage) scene.getWindow();
        window.close();
    }
}
