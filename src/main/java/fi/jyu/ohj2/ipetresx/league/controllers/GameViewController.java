package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.App;
import fi.jyu.ohj2.ipetresx.league.Models.*;
import fi.jyu.ohj2.ipetresx.league.persistance.GameRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonGameRepository;
import javafx.beans.binding.Bindings;
import javafx.beans.property.ObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.swing.*;
import javafx.scene.input.MouseEvent;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.ResourceBundle;

public class GameViewController implements Initializable {
    @FXML
    private Button addButton, deleteButton, editButton;

    @FXML
    private TableView<Game> gameTable;

    private final GameCollection gameCollection = new GameCollection(new JsonGameRepository(Path.of("src/main/java/fi/jyu/ohj2/ipetresx/league/Data/games.json")));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTable();

        addButton.requestFocus();

        Game game = new Game();
        game.setWon(true);
        game.setChampion(new Champion("Aatrox", List.of(), Difficulty.Hard));
        game.setMatchup(new Champion("Yuumi", List.of(), Difficulty.Easy));
        game.setDeaths(10);
        game.setKills(0);
        game.setAssists(4);
        game.setRole(Role.Top);
        gameCollection.addGame(game);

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
        gameTable.sceneProperty().addListener((thing, oldscene, newscene) ->{
                if(newscene != null){
                    newscene.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                        Node target = (Node) event.getTarget();
                        while(target != null) {
                            if (target == gameTable || target == editButton || target == deleteButton)
                                return;
                            target = target.getParent();
                        }
                        gameTable.getSelectionModel().clearSelection();
                    });
                }
        });

        TableColumn<Game, String> result = new TableColumn<>("result");
        result.setCellValueFactory(cell -> cell.getValue().wonProperty().map(
                won -> won ? "Victory" : "Defeat"));
        gameTable.getColumns().add(result);

        TableColumn<Game, String> champion = new TableColumn<>("champion");
        champion.setCellValueFactory(cell -> cell.getValue().championProperty()
                .map(Champion :: getName));
        champion.setCellFactory(col -> new TableCell<>(){
            private final ImageView icon = new ImageView();
            @Override
            protected void updateItem(String name, boolean empty){
                super.updateItem(name, empty);
                if(name == null || empty)
                    setGraphic(null);
                else{
                    icon.setFitWidth(75);
                    icon.setFitHeight(75);
                    icon.setImage(Champion.getChampionIcon(name));
                    setGraphic(icon);
                }
            }
        });
        gameTable.getColumns().add(champion);

        TableColumn<Game, Game> itemColumn = new TableColumn<>("items + k/da");
        /*itemColumn.setCellFactory(column -> {
            TableCell<Game, Game> cell = new TableCell<>(){
                @Override
                protected void updateItem(Game game, boolean empty){
                    super.updateItem(game, empty);
                    if(empty || game == null);
                }
            };
            return cell;
        });
        gameTable.getColumns().add(itemColumn);*/


        TableColumn<Game, String> matchup = new TableColumn<>("matchup");
        matchup.setCellFactory(champion.getCellFactory());
        matchup.setCellValueFactory(cell -> cell.getValue().matchupProperty()
                .map(Champion::getName));
        gameTable.getColumns().add(matchup);

        TableColumn<Game, Number> score = new TableColumn<>("score");
        score.setCellValueFactory(cell -> cell.getValue().scoreProperty());
        gameTable.getColumns().add(score);

        gameTable.setRowFactory(table -> {
            // To make dynamic backgrounds, we are forced to change the function that updates rows internally
            // But we also need even handlers for double-clicking
            // We will make a new table row, using an anonymous subclass with a changed update function,
            // and then we add event handlers to this new row
            TableRow<Game> row = new TableRow<>(){
                @Override
                protected void updateItem(Game game, boolean empty){
                    super.updateItem(game, empty);
                    if(empty || game == null)
                        setBackground(null);
                    else
                        setBackground(game.getWon() ?
                                new Background(new BackgroundFill(Color.valueOf("#3aafc5"), CornerRadii.EMPTY, Insets.EMPTY)) :
                                new Background(new BackgroundFill(Color.valueOf("#c54f3a"), CornerRadii.EMPTY, Insets.EMPTY)));
                }
            };
            row.setOnMouseClicked(event ->{
                    if(event.getClickCount() == 2){
                        openEditView(row.getItem());
                    }
                });
            return row;
            });
    }

    private void addGame(){
        Game game = new Game();
        openEditView(game);
        if(game.getScore() != Integer.MIN_VALUE)
            gameCollection.addGame(game);
    }

    private void openEditView(Game game){
        FXMLLoader loader = new FXMLLoader(App.class.getResource("game-edit.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            GameEditController controller = loader.getController();
            controller.setGame(game);
            Stage stage = new Stage();
            stage.setTitle("Edit game details");
            stage.setScene(scene);
            Image icon = new Image(Objects.requireNonNull(App.class.getResourceAsStream("luca.png")));
            stage.getIcons().add(icon);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.showAndWait();
        }
        catch (IOException e){
            IO.println(e.getMessage());
        }
    }
}
