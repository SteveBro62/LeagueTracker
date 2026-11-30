package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.App;
import fi.jyu.ohj2.ipetresx.league.Models.Champion;
import fi.jyu.ohj2.ipetresx.league.Models.Difficulty;
import fi.jyu.ohj2.ipetresx.league.Models.Game;
import fi.jyu.ohj2.ipetresx.league.Models.GameCollection;
import fi.jyu.ohj2.ipetresx.league.persistance.GameRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonGameRepository;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.stage.Modality;
import javafx.stage.Stage;

import javax.swing.*;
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

    private final GameCollection gameCollection = new GameCollection(new JsonGameRepository(Path.of("src/main/java/fi/jyu/ohj2/ipetresx/league/Data/games.json")));

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        initializeTable();

        Game game = new Game();
        game.setWon(true);
        game.setChampion(new Champion("Aatrox", List.of(), Difficulty.Hard));
        gameCollection.addGame(game);

        deleteButton.setDisable(true);
        deleteButton.setOnAction(event -> {
            gameCollection.deleteGame(gameTable.getSelectionModel().getSelectedItem());
        });

        addButton.setOnAction(event -> {
            addGameView();
        });

        editButton.setDisable(true);
        editButton.setOnAction(event -> {
            editGameView(gameTable.getSelectionModel().getSelectedItem());
        });
    }

    private void initializeTable(){
        gameTable.setItems(gameCollection.getGames());
        gameTable.setEditable(true);

        TableColumn<Game, String> result = new TableColumn<>();
        result.setText("result");
        result.setCellValueFactory(cell ->
                cell.getValue().wonProperty().map(won -> won ? "Victory" : "Defeat"));
        gameTable.getColumns().add(result);

        TableColumn<Game, Number> score = new TableColumn<>();
        score.setText("score");
        score.setCellValueFactory(cell ->
                cell.getValue().scoreProperty());
        gameTable.getColumns().add(score);

        TableColumn<Game, Image> champion = new TableColumn<>();
        champion.setCellValueFactory(cell -> cell.getValue().championProperty().map(champ ->
                getChampionIcon(champ.getName())));
        gameTable.getColumns().add(champion);


        gameTable.setRowFactory(table -> {
            TableRow<Game> row = new TableRow<>();
            row.setOnMouseClicked(event ->{
                if(event.getClickCount() == 2){
                    editGameView(row.getItem());
                }
            });
            return row;
        });
    }

    private void editGameView(Game game){
        Stage stage = openEditView();
        stage.setTitle("Edit game");
        //stage.setGame(game);
        stage.showAndWait();
    }

    private void addGameView(){
        Stage stage = openEditView();
        stage.setTitle("Add a new game");
        Game game = new Game();
        //stage.setGame(game);
        stage.showAndWait();
        if(game.getScore() != Integer.MIN_VALUE)
            gameCollection.addGame(game);
    }

    private Stage openEditView(){
        FXMLLoader loader = new FXMLLoader(App.class.getResource("game-edit.fxml"));
        try {
            Scene scene = new Scene(loader.load());
            Stage stage = new Stage();
            stage.setScene(scene);
            Image icon = new Image(Objects.requireNonNull(App.class.getResourceAsStream("luca.png")));
            stage.getIcons().add(icon);
            stage.initModality(Modality.APPLICATION_MODAL);
            return stage;
        }
        catch (IOException e){
            IO.println(e.getMessage());
        }
        return null;
    }

    private Image getChampionIcon(String name){
        String path = "Icons/champions/" + name + ".png";
        return new Image(Objects.requireNonNull(App.class.getResourceAsStream(path)));
    }
}
