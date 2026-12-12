package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.App;
import fi.jyu.ohj2.ipetresx.league.Models.*;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonGameRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.beans.value.ObservableIntegerValue;
import javafx.collections.ObservableList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javafx.scene.input.MouseEvent;

import javafx.scene.text.Font;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

/**
 * Controller that initializes the view that contains the main TableView for displaying games.<br>
 * Handles adding, deleting and displaying games.<br>
 * Game editing is handled by GameEditController.
 */
public class GameViewController implements Initializable {
    @FXML
    private Button addButton, deleteButton, editButton;

    @FXML
    private TableView<Game> gameTable;

    private final BooleanProperty confirmed = new SimpleBooleanProperty();

    private final GameCollection gameCollection = new GameCollection(new JsonGameRepository(Path.of("src/main/java/fi/jyu/ohj2/ipetresx/league/Data/games.json")));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTable();

        addButton.requestFocus();

        deleteButton.disableProperty().bind(gameTable.getSelectionModel().selectedItemProperty().isNull());
        deleteButton.setOnAction(_ -> gameCollection.deleteGame(gameTable.getSelectionModel().getSelectedItem()));

        addButton.setOnAction(_ -> addGame());

        editButton.disableProperty().bind(gameTable.getSelectionModel().selectedItemProperty().isNull());
        editButton.setOnAction(_ -> openEditView(gameTable.getSelectionModel().getSelectedItem()));
    }

    /**
     * Initializes the TableView.<br>
     * Handles all the graphic details (custom columns and rows).
     */
    private void initializeTable(){
        SortedList<Game> dummyList = new SortedList<>(gameCollection.getGames());
        dummyList.comparatorProperty().bind(gameTable.comparatorProperty());
        gameTable.setItems(dummyList);
        gameTable.setFixedCellSize(100);
        /*
         *  To make deselecting the table actually work when clicking outside it, we can attach an
         *  event filter to the scene of the table to handle mouse clicks and where they land.
         *  Since the scene of the table may not be initialized yet (may be null), we should wait
         *  for it to become non-null first.
         */
        gameTable.sceneProperty().addListener((_, _, newscene) ->{
                if(newscene != null){
                    newscene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                        Node target = (Node) event.getTarget();
                        while(target != null) {
                            if(target == gameTable || target == editButton || target == deleteButton)
                                return;
                            target = target.getParent();
                        }
                        gameTable.getSelectionModel().clearSelection();
                    });
                }
        });

        /*
            To display nodes on top of nodes, we need to listen to completely disjoint pieces of data.
            For efficiency, we make a record class to gather only the needed data, and since updates
            wouldn't be seen this way, we directly bind/unbind the nodes to the underlying data.
            Unbinding is necessary, since the observed object can change when scrolling/adding/deleting
            rows.
         */
        record Result(ObservableIntegerValue length, ObservableBooleanValue won){}
        TableColumn<Game, Result> result = new TableColumn<>("Result + Time");
        result.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(new
                Result(cell.getValue().lengthProperty(), cell.getValue().wonProperty())));
        result.setCellFactory(_ -> new TableCell<>(){
                    private final Label text = new Label();
                    private final Label time = new Label();
                    private final VBox vbox = new VBox();
                    {
                        setAlignment(Pos.CENTER);
                        text.setAlignment(Pos.CENTER);
                        text.setStyle("-fx-font-weight: bold; -fx-font-size: 20px");
                        text.setFont(new Font(20));
                        time.setAlignment(Pos.CENTER);
                        time.setStyle("-fx-font-weight: bold; -fx-font-size: 15px");
                        time.setFont(new Font(15));
                        vbox.setAlignment(Pos.CENTER);
                        vbox.getChildren().addAll(text, time);
                    }
                    @Override
                    protected void updateItem(Result result, boolean empty){
                        super.updateItem(result, empty);
                        if(result == null || empty){
                            setGraphic(null);
                            text.textProperty().unbind();
                            time.textProperty().unbind();
                        }
                        else {
                            text.textProperty().bind(result.won.map(won -> won ? "Victory" : "Defeat"));
                            time.textProperty().bind(result.length.map(time -> {
                                int minutes = (int) time / 60;
                                int seconds = (int) time % 60;
                                return minutes + "m " +
                                        (seconds < 10 ? "0" + seconds : seconds) + "s";
                            }));
                            setGraphic(vbox);
                        }
                    }
                }
        );
        result.setSortable(false);
        gameTable.getColumns().add(result);

        TableColumn<Game, Role> role = getGameRoleTableColumn();
        role.setSortable(false);
        gameTable.getColumns().add(role);

        TableColumn<Game, String> champion = new TableColumn<>("Champion");
        champion.setCellValueFactory(cell -> cell.getValue().championProperty()
                .map(Champion :: getName));
        champion.setCellFactory(_ -> new TableCell<>(){
            private final ImageView icon = new ImageView();
            {
                icon.setFitWidth(75);
                icon.setFitHeight(75);
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(String name, boolean empty){
                super.updateItem(name, empty);
                if(name == null || empty)
                    setGraphic(null);
                else{
                    icon.setImage(Champion.getChampionIcon(name));
                    setGraphic(icon);
                }
            }
        });
        champion.setSortable(false);
        gameTable.getColumns().add(champion);

        record Stats(ObservableIntegerValue kills, ObservableIntegerValue deaths, ObservableIntegerValue assists,
                     ObservableList<Item> items) {}
        TableColumn<Game, Stats> itemColumn = new TableColumn<>("Score + Items");
        itemColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(
                new Stats(cell.getValue().killsProperty(), cell.getValue().deathsProperty(),
                        cell.getValue().assistsProperty(), cell.getValue().getItems())));
        itemColumn.setPrefWidth(260);
        itemColumn.setCellFactory(_ -> new TableCell<>() {
                private final VBox vbox = new VBox();
                private final Text k = new Text();
                private final Text d = new Text();
                private final Text a = new Text();
            private final ListView<Item> items = Item.displayItemList();
                {
                    items.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
                    setAlignment(Pos.CENTER);
                    vbox.setAlignment(Pos.CENTER);
                    k.setStyle("-fx-font-weight: bold; -fx-font-size: 20px");
                    k.setFont(new Font(20));
                    d.setFill(Color.valueOf("#a3201a"));
                    d.setStyle("-fx-font-weight: bold; -fx-font-size: 20px;");
                    d.setFont(new Font(20));
                    a.setStyle("-fx-font-weight: bold; -fx-font-size: 20px");
                    a.setFont(new Font(20));
                    TextFlow kda = new TextFlow(k, d, a);
                    kda.setTextAlignment(TextAlignment.CENTER);
                    vbox.getChildren().addAll(List.of(kda, items));
                    items.setMouseTransparent(true);
                }
                @Override
                protected void updateItem(Stats stats, boolean empty){
                    super.updateItem(stats, empty);
                    if(empty || stats == null){
                        items.setItems(null);
                        k.textProperty().unbind();
                        d.textProperty().unbind();
                        a.textProperty().unbind();
                        k.setText(null);
                        d.setText(null);
                        a.setText(null);
                        setGraphic(null);
                    }
                    else {
                        k.textProperty().bind(Bindings
                                .format("%d/", stats.kills));
                        d.textProperty().bind(Bindings
                                .format("%d", stats.deaths));
                        a.textProperty().bind(Bindings
                                .format("/%d", stats.assists));
                        items.setItems(stats.items);
                        setGraphic(vbox);
                    }
                }
            }
        );
        itemColumn.setSortable(false);
        gameTable.getColumns().add(itemColumn);

        TableColumn<Game, String> matchup = new TableColumn<>("Matchup");
        matchup.setCellFactory(champion.getCellFactory());
        matchup.setCellValueFactory(cell -> cell.getValue().matchupProperty()
                .map(Champion::getName));
        matchup.setSortable(false);
        gameTable.getColumns().add(matchup);

        TableColumn<Game, Number> rating = new TableColumn<>("Rating");
        rating.setCellValueFactory(cell -> cell.getValue().ratingProperty());
        rating.setCellFactory(_ -> new TableCell<>(){
                private final Label text = new Label();
                {
                    setAlignment(Pos.CENTER);
                    text.setAlignment(Pos.CENTER);
                    text.setStyle("-fx-font-weight: bold; -fx-font-size: 20px");
                    text.setFont(new Font(20));
                }
                @Override
                protected void updateItem(Number score, boolean empty){
                    super.updateItem(score, empty);
                    if(score == null || empty){
                        setGraphic(null);
                    }
                    else {
                        text.setText(score.toString());
                        setGraphic(text);
                    }
                }
            }
        );
        gameTable.getColumns().add(rating);

        /*
            To change the background colour of the rows, we need to change the row factory function.
            We need to bind/unbind it to the observed game's won property.
            This is also where can make double-clicking rows open the editing view.
         */
        gameTable.setRowFactory(_ -> {
            TableRow<Game> row = new TableRow<>(){
                @Override
                protected void updateItem(Game game, boolean empty){
                    super.updateItem(game, empty);
                    if(empty || game == null) {
                        backgroundProperty().unbind();
                        setBackground(null);
                    }
                    else {
                        backgroundProperty().bind(game.wonProperty().map(_ -> game.getWon() ?
                                new Background(new BackgroundFill(Color.valueOf("#5469ab"), CornerRadii.EMPTY, Insets.EMPTY)) :
                                new Background(new BackgroundFill(Color.valueOf("#b84a47"), CornerRadii.EMPTY, Insets.EMPTY))));
                    }
                }
            };
            row.setBorder(new Border(new BorderStroke(Paint.valueOf(Color.BLACK.toString()),
                    BorderStrokeStyle.SOLID, CornerRadii.EMPTY, BorderWidths.DEFAULT)));
            row.setOnMouseClicked(event ->{
                    if(event.getClickCount() == 2 && row.getItem() != null){
                        openEditView(row.getItem());
                    }
                });
            return row;
            });
    }

    private static TableColumn<Game, Role> getGameRoleTableColumn() {
        TableColumn<Game, Role> role = new TableColumn<>("Role");
        role.setCellValueFactory(cell -> cell.getValue().roleProperty());
        role.setCellFactory(_ -> new TableCell<>(){
            private final ImageView icon = new ImageView();
            {
                icon.setFitWidth(50);
                icon.setFitHeight(50);
                setAlignment(Pos.CENTER);
            }
            @Override
            protected void updateItem(Role role, boolean empty){
                super.updateItem(role, empty);
                if(role == null || empty){
                    setGraphic(null);
                }
                else {
                    icon.setImage(Role.getRoleIcon(role));
                    setGraphic(icon);
                }
            }
        });
        return role;
    }

    public GameCollection getGameCollection() {
        return gameCollection;
    }

    /**
     * Adds a game to the collection.<br>
     * Opens the editing view to request data about the game.<br>
     * If the user cancels the operation (either by closing the window or by pressing exit),
     * doesn't proceed forward.
     */
    private void addGame(){
        Game game = new Game();
        openEditView(game);
        if(confirmed.getValue())
            gameCollection.addGame(game);
    }

    /**
     * Opens the editing view to change/add information about a game.<br>
     * @param game The Game object.
     */
    private void openEditView(Game game){
        FXMLLoader loader = new FXMLLoader(App.class.getResource("game-edit.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            GameEditController controller = loader.getController();
            confirmed.setValue(false);
            controller.setGame(game, confirmed);
            Stage stage = new Stage();
            stage.setTitle("Edit game details");
            stage.setScene(scene);
            Image icon = new Image(Objects.requireNonNull(App.class.getResourceAsStream("luca.png")));
            stage.getIcons().add(icon);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setMinHeight(600);
            stage.setMinWidth(700);
            stage.showAndWait();
        }
        catch (IOException e){
            IO.println(e.getMessage());
        }

    }
}
