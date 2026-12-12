
package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.*;
import java.util.stream.Collectors;
import javafx.scene.control.ProgressBar;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class StatsViewController implements Initializable {

//Scenebuilder stuff
    @FXML
    private PieChart championsChartAllTime, championsChartRecent, classesChartAllTime, classesChartRecent;

    @FXML
    private Label topShareRecent, topShareAllTime, jungleShareRecent, jungleShareAllTime,midShareRecent;
    @FXML
    private Label  midShareAllTime, botShareRecent, botShareAllTime, supportShareRecent, supportShareAllTime;
    @FXML
    private Label winRateLabelAllTime, kdaLabelAllTime, goldLabelAllTime, gameLengthLabelAllTime;
    @FXML
    private Label winRateLabelRecent, kdaLabelRecent, goldLabelRecent, gameLengthLabelRecent;

    @FXML
    private ProgressBar winRateBarAllTime, kdaBarAllTime, goldBarAllTime, gameLengthBarAllTime;
    @FXML
    private ProgressBar winRateBarRecent, kdaBarRecent, goldBarRecent, gameLengthBarRecent;

    private GameCollection gameCollection;

    private int size;
    private String keyWord;
    private Scene myScene;

    public void setGameCollection(GameCollection gameCollection) {
        this.gameCollection = gameCollection;

        displayStats(gameCollection.getGames().size(), "AllTime");
        displayStats(5, "Recent");
    }

    private void displayStats(int size, String keyWord){
        this.size = size;
        this.keyWord = keyWord;
        myScene = topShareAllTime.getScene();
        /*
        displayTopChampions();
        displayPerformance();*/
        displayClassChart();
        displayChampionsChart();
        displayRoleShare();
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    // get three most played champs
    private Map<String, Long> getTopChampions() {
        return getGameList().stream()
                .collect(Collectors.groupingBy(
                        game -> game.getChampion().getName(),
                        Collectors.counting() ))   // counts how many games in each group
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
    /*private void displayTopChampions() {

        Map<String, Long> champions = getTopChampions();

        for (Map.Entry<String, Long> entry : champions.entrySet()) {

            String championName = entry.getKey();
            Long gamesPlayed = entry.getValue();

            ImageView icon = new ImageView(Champion.getChampionIcon(championName));

            icon.setFitWidth(40);
            icon.setFitHeight(40);
            icon.setPreserveRatio(true);

            Label name = new Label(championName);
            Label games = new Label(gamesPlayed + " games");

            HBox row = new HBox(10, icon, name, games);

            championStatsContainer.getChildren().add(row);
        }
    }*/

    private Map<String, Long> getTopClasses() {

        return getGameList().stream()
                .flatMap(game -> game.getChampion().getClasses().stream())
                .collect(Collectors.groupingBy(className -> className, Collectors.counting()))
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

    /*
    private void displayPerformance() {

        performanceContainer.getChildren().clear();


        int totalGames = gameCollection.getGames().size();

        int wins = (int) gameCollection.getGames().stream()
                .filter(Game::getWon)
                .count();

        int losses = totalGames - wins;

        double winRate = totalGames == 0 ? 0 : (double) wins / totalGames * 100;

        double averageKDA = getAverageKDA();

        Label total = new Label("Total games: " + totalGames);
        Label winLoss = new Label("Wins: " + wins + " | Losses: " + losses);

        performanceContainer.getChildren().addAll(
                total,
                winLoss,
                createPerformanceBar(
                        String.format("Win rate: %.1f%%", winRate),
                        winRate / 100
                ),
                createPerformanceBar(
                        String.format("Average KDA: %.2f", averageKDA),
                        Math.min(averageKDA / 10, 1)
                )
        );
    }

    */
    private double getAverageKDA() {

        if (gameCollection.getGames().isEmpty())
            return 0;

        return gameCollection.getGames().stream()
                .mapToDouble(game ->
                        (game.getKills() + game.getAssists()) / (double) (game.getDeaths() == 0? 1: game.getDeaths()))
                .average()
                .orElse(0);
    }

    private void displayClassChart() {
        ObservableList<PieChart.Data> slices = FXCollections.observableArrayList();

        long sum = 0;
        for (Map.Entry<String, Long> entry : getTopClasses().entrySet()) {
            slices.add(new PieChart.Data(entry.getKey(), entry.getValue()));
            sum += entry.getValue();
        }
        slices.add(new PieChart.Data("Other", size - sum));
        PieChart chart = (PieChart) lookup("classesChart");
        chart.setData(slices);
    }

    private void displayChampionsChart() {
        ObservableList<PieChart.Data> slices = FXCollections.observableArrayList();

        long sum = 0;
        for (Map.Entry<String, Long> entry : getTopChampions().entrySet()) {
            slices.add(new PieChart.Data(entry.getKey(), entry.getValue()));
        }

        slices.add(new PieChart.Data("Other", size - sum));
        PieChart chart = (PieChart) lookup("championsChart");
        chart.setData(slices);
    }

    private void displayRoleShare(){
        for(Role role : Role.values()){
            double count = getGameList().stream().
                    map(Game :: getRole).filter(role::equals).count();
            Label roleShare = (Label) lookup(role.name().toLowerCase() + "Share");
            roleShare.setText(String.format("%d%%", Math.round(count / size * 100)));
        }
    }

    private Node lookup(String id){
        return myScene.lookup("#" + id + keyWord);
    }

    private List<Game> getGameList(){
        return gameCollection.getGames().subList(0, size);
    }
}
