
package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;

import java.awt.*;
import java.net.URL;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;
import javafx.scene.control.ProgressBar;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

public class StatsViewController implements Initializable {
    @FXML
    private HBox hbox;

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
        myScene = hbox.getScene();
        displayPerformance();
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
                        (a, _) -> a,
                        LinkedHashMap::new
                ));
    }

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
                        (a, _) -> a,
                        LinkedHashMap::new
                ));
    }

    private void displayPerformance() {
        displayKDA();
        displayWinRate();
        displayGold();
        displayGameLength();
    }

    private void displayKDA(){
        double kills, deaths, assists;
        kills = getGameList().stream().mapToInt(Game::getKills).sum();
        deaths = getGameList().stream().mapToInt(Game::getDeaths).sum();
        assists = getGameList().stream().mapToInt(Game::getAssists).sum();
        Label kda = (Label) lookup("kdaLabel");
        ProgressBar bar = (ProgressBar) lookup("kdaBar");
        if(deaths == 0) {
            kda.setText("Perfect");
            bar.setProgress(1);
        }
        else {
            kda.setText(String.format("%.2f", (kills + assists) / deaths));
            bar.setProgress(Math.clamp((kills + assists) / deaths / 5, 0, 1));
        }
    }

    private void displayWinRate(){
        double wins;
        wins = getGameList().stream().map(Game::getWon).filter(won -> won).count();
        Label winRate = (Label) lookup("winRateLabel");
        ProgressBar bar = (ProgressBar) lookup("winRateBar");
        winRate.setText(String.format("%d%%", Math.round(wins / size * 100)));
        double progress = wins / size;
        if(progress < 0.5) {
            winRate.setTextFill(Color.valueOf("#a3201a"));
            winRate.setStyle("-fx-font-weight: bold");
            bar.setStyle("-fx-accent: #bc3220");
        }
        else if(progress < 0.6){
            winRate.setTextFill(null);
            winRate.setStyle(null);
            bar.setStyle(null);
        }
        else{
            winRate.setTextFill(Color.valueOf("#a3201a"));
            winRate.setStyle("-fx-font-weight: bold");
            bar.setStyle("-fx-accent: #30bf60");
        }
        bar.setProgress(wins / size);
    }

    private void displayGold(){
        OptionalDouble gold;
        gold = getGameList().stream().mapToDouble(game -> game.getGold() / game.getLength() * 60).average();
        Label winRate = (Label) lookup("goldLabel");
        ProgressBar bar = (ProgressBar) lookup("goldBar");
        if(gold.isPresent()){
            winRate.setText(String.format("%.2f", gold.getAsDouble()));
            bar.setProgress(Math.clamp((gold.getAsDouble() - 200) / 300, 0, 1));
        }
    }

    private void displayGameLength(){
        double time;
        time = getGameList().stream().mapToDouble(Game::getLength).sum() / size;
        Label length = (Label) lookup("gameLengthLabel");
        ProgressBar bar = (ProgressBar) lookup("gameLengthBar");
        int minutes = (int) time / 60;
        int seconds = (int) time % 60;
        length.setText(minutes + ":" + (seconds < 10 ? "0" + seconds : seconds));
        bar.setProgress(Math.clamp((time - 15 * 60) / (15 * 60), 0, 1));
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
