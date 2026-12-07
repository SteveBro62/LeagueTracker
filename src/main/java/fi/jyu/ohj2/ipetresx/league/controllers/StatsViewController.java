
package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

public class StatsViewController implements Initializable {

    @FXML
    private VBox championStatsContainer, performanceContainer, classStatsContainer;

    @FXML
    private HBox highestWinrateContainer;

    private GameCollection gameCollection;

    public void setGameCollection(GameCollection gameCollection) {
        this.gameCollection = gameCollection;

        displayTopChampions();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    // get three most played champs
    private Map<String, Long> getTopChampions() {

        return gameCollection.getGames().stream()
                .collect(Collectors.groupingBy(
                        game -> game.getChampion().getName(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (a, b) -> a,
                        LinkedHashMap::new
                ));
    }

    // show three most played champs
    private void displayTopChampions() {

        championStatsContainer.getChildren().clear();

        Map<String, Long> champions = getTopChampions();

        for (Map.Entry<String, Long> entry : champions.entrySet()) {

            String championName = entry.getKey();
            Long gamesPlayed = entry.getValue();

            ImageView icon = new ImageView(
                    Champion.getChampionIcon(championName)
            );

            icon.setFitWidth(40);
            icon.setFitHeight(40);
            icon.setPreserveRatio(true);

            Label name = new Label(championName);
            Label games = new Label(gamesPlayed + " games");

            HBox row = new HBox(10, icon, name, games);

            championStatsContainer.getChildren().add(row);
        }
    }
}
