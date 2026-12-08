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
        deleteButton.setOnAction(event -> {
            gameCollection.deleteGame(gameTable.getSelectionModel().getSelectedItem());
        });

        addButton.setOnAction(event -> {
            addGame();
        });

        editButton.disableProperty().bind(gameTable.getSelectionModel().selectedItemProperty().isNull());
        editButton.setOnAction(event -> {
            openEditView(gameTable.getSelectionModel().getSelectedItem());
        });
    }

    private void initializeTable(){
        gameTable.setItems(gameCollection.getGames());
        gameTable.setFixedCellSize(100);
        gameTable.sceneProperty().addListener((thing, oldscene, newscene) ->{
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

        record Result(ObservableIntegerValue length, ObservableBooleanValue won){}
        TableColumn<Game, Result> result = new TableColumn<>("Result + Time");
        result.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(new
                Result(cell.getValue().lengthProperty(), cell.getValue().wonProperty())));
        result.setCellFactory(col -> new TableCell<>(){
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
                                return String.valueOf(minutes + "m " +
                                        (seconds < 10 ? "0" + seconds : seconds) + "s");
                            }));
                            setGraphic(vbox);
                        }
                    }
                }
        );
        gameTable.getColumns().add(result);

        TableColumn<Game, Role> role = new TableColumn<>("Role");
        role.setCellValueFactory(cell -> cell.getValue().roleProperty());
        role.setCellFactory(thing -> new TableCell<>(){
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
        gameTable.getColumns().add(role);

        TableColumn<Game, String> champion = new TableColumn<>("Champion");
        champion.setCellValueFactory(cell -> cell.getValue().championProperty()
                .map(Champion :: getName));
        champion.setCellFactory(col -> new TableCell<>(){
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
        gameTable.getColumns().add(champion);

        record Stats(ObservableIntegerValue kills, ObservableIntegerValue deaths, ObservableIntegerValue assists,
                     ObservableList<Item> items) {}
        TableColumn<Game, Stats> itemColumn = new TableColumn<>("Score + Items");
        itemColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(
                new Stats(cell.getValue().killsProperty(), cell.getValue().deathsProperty(),
                        cell.getValue().assistsProperty(), cell.getValue().getItems())));
        itemColumn.setPrefWidth(260);
        itemColumn.setCellFactory(col -> new TableCell<>() {
                private final VBox vbox = new VBox();
                private final Label kda = new Label();
                private final ListView<Item> items = Item.displayItemList();
                {
                    items.setStyle("-fx-background-color: transparent; -fx-control-inner-background: transparent;");
                    setAlignment(Pos.CENTER);
                    vbox.setAlignment(Pos.CENTER);
                    vbox.getChildren().addAll(List.of(kda, items));
                    kda.setAlignment(Pos.CENTER);
                    kda.setStyle("-fx-font-weight: bold; -fx-font-size: 20px");
                    kda.setFont(new Font(20));
                    items.setMouseTransparent(true);
                }
                @Override
                protected void updateItem(Stats stats, boolean empty){
                    super.updateItem(stats, empty);
                    if(empty || stats == null){
                        items.setItems(null);
                        kda.textProperty().unbind();
                        kda.setText(null);
                        setGraphic(null);
                    }
                    else {
                        kda.textProperty().bind(Bindings
                                .format("%d/%d/%d", stats.kills, stats.deaths, stats.assists));
                        items.setItems(stats.items);
                        setGraphic(vbox);
                    }
                }
            }
        );
        gameTable.getColumns().add(itemColumn);


        TableColumn<Game, String> matchup = new TableColumn<>("Matchup");
        matchup.setCellFactory(champion.getCellFactory());
        matchup.setCellValueFactory(cell -> cell.getValue().matchupProperty()
                .map(Champion::getName));
        gameTable.getColumns().add(matchup);

        TableColumn<Game, Number> rating = new TableColumn<>("Rating");
        rating.setCellValueFactory(cell -> cell.getValue().ratingProperty());
        rating.setCellFactory(col -> new TableCell<>(){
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

        gameTable.setRowFactory(table -> {
            TableRow<Game> row = new TableRow<>(){
                @Override
                protected void updateItem(Game game, boolean empty){
                    super.updateItem(game, empty);
                    if(empty || game == null) {
                        backgroundProperty().unbind();
                        setBackground(null);
                    }
                    else {
                        backgroundProperty().bind(game.wonProperty().map(won -> game.getWon() ?
                                new Background(new BackgroundFill(Color.valueOf("#3aafc5"), CornerRadii.EMPTY, Insets.EMPTY)) :
                                new Background(new BackgroundFill(Color.valueOf("#c54f3a"), CornerRadii.EMPTY, Insets.EMPTY))));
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

    public GameCollection getGameCollection() {
        return gameCollection;
    }
    private void addGame(){
        Game game = new Game();
        openEditView(game);
        if(confirmed.getValue())
            gameCollection.addGame(game);
    }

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
