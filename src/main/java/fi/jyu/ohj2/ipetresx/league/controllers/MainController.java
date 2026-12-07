package fi.jyu.ohj2.ipetresx.league.controllers;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.input.MouseEvent;

import java.io.IOException;
import java.net.URL;
import java.nio.file.Path;
import java.util.ResourceBundle;

public class MainController implements Initializable {
    @FXML
    private Tab gamesTab, statsTab;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle){
        GameViewController gamesController = loadScene(Path.of("game-view.fxml"), gamesTab).getController();
        StatsViewController statsController = loadScene(Path.of("stats-view.fxml"), statsTab).getController();
        statsTab.addEventFilter(MouseEvent.MOUSE_CLICKED, event ->{
            if(!statsTab.isSelected()){
                statsController.setGameCollection(gamesController.getGameCollection());
            }
        });
    }

    private FXMLLoader loadScene(Path path, Tab tab){
        FXMLLoader loader = new FXMLLoader(App.class.getResource(path.toString()));
        try {
            tab.setContent(loader.load());
            return loader;
        }
        catch (IOException e){
            IO.println(e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
