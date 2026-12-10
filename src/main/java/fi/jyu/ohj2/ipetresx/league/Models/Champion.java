package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.scene.image.Image;
import java.util.*;

import java.util.List;

/**
 * Represents the champions one can play.<br>
 * All champions can be found in "Data/champions.json".<br>
 * Each champion also has a difficulty and some in-game classes that it belongs to.
 */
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

    public Difficulty getDifficulty(){
        return difficulty;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setDifficulty(Difficulty difficulty){
        this.difficulty = difficulty;
    }

    public void setClasses(List<String> classes){
        this.classes.clear();
        if(classes != null && !classes.isEmpty())
            this.classes.addAll(classes);
    }

    public double difficultyCoefficient(){
        return difficulty.getValue();
    }

    /**
     * Static function for getting a ready-to-use Image node displaying a champion's icon. <br>
     * Pulls the icon from resources ("Icons/champions").
     * @param name the name of the champion
     * @return The Image node displaying the icon
     */
    public static Image getChampionIcon(String name){
        String path = "Icons/champions/" + name + ".png";
        return new Image(Objects.requireNonNull(App.class.getResourceAsStream(path)));
    }
}