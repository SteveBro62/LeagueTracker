package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.*;

import java.util.List;

public class Item {
    private  String name;
    private  int gold;
    private final List<String> goodAgainst = new ArrayList<>();

    // Constructor
    public Item(String name, int gold, List<String> goodAgainst) {
        this.name = name;
        this.gold = gold;
        if(goodAgainst != null && !goodAgainst.isEmpty()) {
            this.goodAgainst.addAll(goodAgainst);
        }
    }

    public Item(){}

    // Getters
    public String getName() {
        return name;
    }

    public int getGold() {
        return gold;
    }

    public List<String> getGoodAgainst() {
        return goodAgainst;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setGold(int gold){
        this.gold = gold;
    }

    public void setGoodAgainst(List<String> classes){
        if(classes != null && !classes.isEmpty()) {
            goodAgainst.addAll(classes);
        }
    }

    public static ImageView getItemIcon(String name){
        String path = "Icons/items/" + name + ".png";
        ImageView image = new ImageView(new Image(Objects.requireNonNull(App.class.getResourceAsStream(path))));;
        image.setFitHeight(75);
        image.setFitWidth(75);
        return image;
    }
}