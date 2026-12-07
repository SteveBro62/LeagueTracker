package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.Models.*;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;


import java.net.URL;
import java.util.ResourceBundle;

public class StatsViewController implements Initializable {

    @FXML private VBox championStatsContainer, performanceContainer, classStatsContainer;
    @FXML private HBox highestWinrateContainer;

    private GameCollection gameCollection;

    public void setGameCollection(GameCollection gameCollection) {
        this.gameCollection = gameCollection;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

    }
}