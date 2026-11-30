package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.*;

import java.util.List;

public class Champion {
    private  String name;
    private final List<String> classes = new ArrayList<>();
    private  Difficulty difficulty;

    // Constructor
    public Champion(String name, List<String> classes, Difficulty difficulty) {
        this.name = name;
        if(!classes.isEmpty())
            this.classes.addAll(classes);
        this.difficulty = difficulty;
    }

    public Champion(){}

    // Getters
    public String getName() {
        return name;
    }

    public List<String> getClasses() {
        return classes;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setClasses(List<String> classes){
        if(classes != null && !classes.isEmpty())
            this.classes.addAll(classes);
    }

    public void setDifficulty(Difficulty difficulty){
        this.difficulty = difficulty;
    }

    public int difficultyCoefficient(){
        return difficulty.getValue();
    }

    public static ImageView getChampionIcon(String name){
        String path = "Icons/champions/" + name + ".png";
        ImageView image = new ImageView(new Image(Objects.requireNonNull(App.class.getResourceAsStream(path))));;
        image.setFitHeight(75);
        image.setFitWidth(75);
        return image;
    }
}