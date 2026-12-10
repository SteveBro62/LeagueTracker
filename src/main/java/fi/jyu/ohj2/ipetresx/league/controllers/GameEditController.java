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

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Controller that initializes the view that handles the editing of game's content.<br>
 * Loads the current list of champions/items from Data.
 */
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
        /*
            Loading the complete list of champions/items from data.
         */
        JsonItemRepository.loadItems(itemCollection);
        JsonChampionRepository.loadChampions(championCollection);

        /*
         *  To make deselecting the item icons actually work when clicking outside the item ListView,
         *  we can attach an event filter to the scene of the ListView to handle mouse clicks and where
         *  they land. Since the scene may not be initialized yet (may be null), we should
         *  wait for it to become non-null first.
         */
        championImage.sceneProperty().addListener((_, _, newscene) ->{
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

        /*
            Initialize the ListViews for items/champions and add them to the search bars
         */
        initializeItemSelection();
        initializeChampionSelection();
        initializeMatchupSelection();

        /*
            Adds the existing roles to list of options.
         */
        for (Role role : Role.values()) {
            MenuItem menuItem = new MenuItem(role.toString());

            menuItem.setOnAction(_ -> selectedRole.setValue(role));

            roleMenuButton.getItems().add(menuItem);
        }

        /*
            Adding actions to buttons.
         */
        addItemButton.setOnAction(_ -> addItem());
        removeItemButton.setOnAction(_ -> removeItem());
        confirmButton.setOnAction(_ -> confirmGame());
        exitButton.setOnAction(_ -> closeWindow());

        addItemButton.setDisable(true);

        /*
            Initially, the warning text should be completely invisible to both the user and the
            application.
         */
        warningText.setManaged(false);
        warningText.setStyle("-fx-text-fill : red; -fx-font-weight : bold");
        warningText.setMouseTransparent(true);
        warningText.setMaxWidth(400);

        initializeItemList();

        /*
            To update the icons when data changes (from user input), we add listeners to the selected data
            that handle the updates.
        */
        selectedRole.addListener(_ -> {
            roleImage.setImage(Role.getRoleIcon(selectedRole.getValue()));
            roleMenuButton.setText(selectedRole.getValue().toString());
        });

        selectedMatchup.addListener(_ ->{
            matchupImage.setImage(Champion.getChampionIcon(selectedMatchup.getValue().getName()));
            matchupSearchBar.setText(selectedMatchup.getValue().getName());
        });

        selectedChampion.addListener(_ ->{
            championImage.setImage(Champion.getChampionIcon(selectedChampion.getValue().getName()));
            championSearchBar.setText(selectedChampion.getValue().getName());
        });

        /*
            Set a character limit for text inputs (fields).
         */
        killsField.lengthProperty().addListener(_ ->{
            if(killsField.getLength() > 3){
                killsField.setText(killsField.getText().substring(0, 3));
            }
        });
        assistsField.lengthProperty().addListener(_ ->{
            if(assistsField.getLength() > 3){
                assistsField.setText(assistsField.getText().substring(0, 3));
            }
        });
        deathsField.lengthProperty().addListener(_ ->{
            if(deathsField.getLength() > 3){
                deathsField.setText(deathsField.getText().substring(0, 3));
            }
        });
        minutesField.lengthProperty().addListener(_ -> {
            if(minutesField.getLength() > 3)
                minutesField.setText(minutesField.getText().substring(0, 3));
        });
        secondsField.lengthProperty().addListener(_ -> {
            if(secondsField.getLength() > 2)
                secondsField.setText(secondsField.getText().substring(0, 2));
        });

        /*
            This is the section that handles the initialization of search bars (for items and champions).
            The search bar itself is a text field. Each text field holds a context menu. Each context
            menu holds a context menu item, to which we attach the actual ListView containing the options.
            We need the context menu to limit the amount of options being shown.
            Whenever the search bar gets deselected, we reset the text to the selected option
            so that the user always knows the last selected object.
            Resetting the text opens up the list, so we must close it manually.
         */
        setupSearch(championSearchBar, championContextMenu, championsListView);
        setupSearch(matchupSearchBar, matchupContextMenu, matchupsListView);
        setupSearch(itemSearchBar, itemContextMenu, itemsListView);
        championSearchBar.focusedProperty().addListener((_, _, _) ->{
            if(!championSearchBar.isFocused() && selectedChampion.getValue() != null) {
                championSearchBar.setText(selectedChampion.getValue().getName());
                championContextMenu.hide();
            }
        });
        matchupSearchBar.focusedProperty().addListener((_, _, _) ->{
            if(!matchupSearchBar.isFocused() && selectedMatchup.getValue() != null) {
                matchupSearchBar.setText(selectedMatchup.getValue().getName());
                matchupContextMenu.hide();
            }
        });
        itemSearchBar.focusedProperty().addListener((_, _, _) ->{
            if(!itemSearchBar.isFocused() && selectedItem != null) {
                itemSearchBar.setText(selectedItem.getName());
                itemContextMenu.hide();
            }
        });
    }

    /**
     * Handles the logic behind the search bar (character limit, clicking/pressing enter/escape).
     * @param searchBar The text field representing the search bar.
     * @param contextMenu The context menu of the text field.
     * @param listView The ListView attached to the context menu item.
     */
    private void setupSearch(TextField searchBar, ContextMenu contextMenu, ListView<?> listView){
        searchBar.textProperty().addListener((_, _, _) ->{
            if(searchBar.getText().length() > 20)
                searchBar.setText(searchBar.getText().substring(0, 20));
            if(!contextMenu.isShowing())
                contextMenu.show(searchBar, Side.BOTTOM, 0, 0);
        });
        searchBar.setOnMouseClicked(_ -> {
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

    /**
     * Initializes the ListView observing the list of current champions and
     * handles most of the logic behind selecting a champion.<br>
     * The ListView must display only the names of the champions.<br>
     * The list should also display only about 10 champions at once.
     */
    private void initializeChampionSelection(){
        /*
            See initializeItemSelection() for more details
            --- down below
         */
        championsListView.setFixedCellSize(20);
        championsListView.setPrefHeight(20 * 10 + 2);
        championsListView.setPrefHeight(20 * 10 + 2);
        championFilter.predicateProperty().bind(championSearchBar.textProperty().map(text ->
                (champion -> champion.getName().toLowerCase().startsWith(text.toLowerCase()))));
        championsListView.setItems(championFilter);
        championMenu.setContent(championsListView);
        championMenu.setHideOnClick(false);
        championsListView.getSelectionModel().selectedItemProperty().addListener(_ ->
                Platform.runLater(() -> {
        Champion champion = championsListView.getSelectionModel().getSelectedItem();
        if(champion != null){
            selectedChampion.setValue(champion);
            championsListView.getSelectionModel().clearSelection();
        }}));
        championsListView.setCellFactory(_ -> new ListCell<>(){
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

    /**
     * Initializes the ListView observing the list of current champions and
     * handles most of the logic behind selecting a matchup.<br>
     * The ListView must display only the names of the champions.<br>
     * The list should also display only about 10 champions at once.
     */
    private void initializeMatchupSelection(){
        /*
            See initializeItemSelection() for more details
             --- down below
         */
        matchupsListView.setFixedCellSize(20);
        matchupsListView.setPrefHeight(20 * 10 + 2);
        matchupsListView.setPrefHeight(20 * 10 + 2);
        matchupFilter.predicateProperty().bind(matchupSearchBar.textProperty().map(text ->
                (champion -> champion.getName().toLowerCase().startsWith(text.toLowerCase()))));
        matchupsListView.setItems(matchupFilter);
        matchupMenu.setContent(matchupsListView);
        matchupMenu.setHideOnClick(false);
        matchupsListView.getSelectionModel().selectedItemProperty().addListener(_ ->
                Platform.runLater(() -> {
        Champion champion = matchupsListView.getSelectionModel().getSelectedItem();
        if(champion != null){
            selectedMatchup.setValue(champion);
        }}));
        matchupsListView.setCellFactory(championsListView.getCellFactory());
    }

    /**
     * Initializes the ListView observing the list of current items and
     * handles most of the logic behind selecting an item.<br>
     * The ListView must display only the names of the items.<br>
     * The list should also display only about 10 items at once.
     */
    private void initializeItemSelection(){
        itemsListView.setFixedCellSize(20);
        itemsListView.setPrefHeight(20 * 10 + 2);
        itemsListView.setPrefHeight(20 * 10 + 2);
        /*
            We use a filtered list to display only the names matching the search bar prefix.
            Since the input text changes when typing, the filter process must also change along with it.
            So, we bind the filtering to the text property of the search bar.
         */
        itemFilter.predicateProperty().bind(itemSearchBar.textProperty().map(text -> (item ->
                item.getName().toLowerCase().startsWith(text.toLowerCase()))));
        itemsListView.setItems(itemFilter);
        itemMenu.setContent(itemsListView);
        itemMenu.setHideOnClick(false);
        /*
            Selecting an option changes the selected item. Changing the selected item triggers the
            listener that also changes the default text of the search bar to the name of the item.
            Changing the text of the search bar triggers a re-filtering of the list.
            The new list doesn't match with the old one, and because all of this happens simultaneously,
            the ListView's selected item may become null during the process.
            Because of that, we have to run some actions "later", so we use the runlater() function.
         */
        itemsListView.getSelectionModel().selectedItemProperty().addListener(_ -> Platform.runLater(() -> {
        Item item = itemsListView.getSelectionModel().getSelectedItem();
        if(item != null){
            selectedItem = item;
            addItemButton.setDisable(false);
            itemSearchBar.setText(item.getName());
        }}));
        itemsListView.setCellFactory(_ -> new ListCell<>(){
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

    /**
     *  Initializes the list containing the game's items.<br>
     *  This list is used for displaying the item icons.<br>
     *  Also handles the logic for disabling the remove button when there is no item selected.
     */
    private void initializeItemList(){
        myItemsListView.setItems(myItems);
        myItemsListView.setCellFactory(Item.displayItemList().getCellFactory());
        myItemsListView.setEditable(false);
        myItemsListView.setPrefWidth(260);
        myItemsListView.setMaxHeight(50);
        removeItemButton.disableProperty().bind(myItemsListView.getSelectionModel().selectedItemProperty().isNull());
    }

    /**
     * Function used by the GameViewController to set the game that needs to be edited.<br>
     * Also updates the fields to visually represent the initial data.<br>
     * Updates the given confirmed parameter to reflect whether the changes were kept or not.
     * @param game The game being edited.
     * @param confirmed The result of the editing process.
     */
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

    /**
     * Adds the selected item to the item list (ListView).
     * The item cannot be null.<br>
     * Doesn't add the item if: there are already 6 items (max. size), or the item's uniqueness
     * category clashes with an already added item.
     */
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

    /**
     * Removes the user-selected item from the list.<br>
     * The user can select the item by clicking its icon.
     */
    private void removeItem() {
        Item selected = myItemsListView.getSelectionModel().getSelectedItem();
        if (selected != null) {
            myItemsListView.getItems().remove(selected);
        }
    }

    /**
     * Called when the user clicks the "confirm" button.<br>
     * Checks the input data before making the changes permanent.<br>
     * If data is missing/malformed, rejects the operation and shows a warning message.
     */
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

    /**
     * Shows a warning message to the user.
     * @param text The warning text.
     */
    private void warn(String text){
        warningText.setText(text);
        warningText.setManaged(true);
        warningText.setVisible(true);
    }

    /**
     * Called when the user clicks the "exit" button.<br>
     * Closes the window and interrupts the editing process.
     */
    private void closeWindow(){
        Scene scene = championImage.getScene();
        Stage window = (Stage) scene.getWindow();
        window.close();
    }
}
