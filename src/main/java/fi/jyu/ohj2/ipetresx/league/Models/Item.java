package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.geometry.Orientation;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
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

    public static Image getItemIcon(String name){
        String path = "Icons/items/" + name + ".png";
        return new Image(Objects.requireNonNull(App.class.getResourceAsStream(path)));
    }

    public static ListView<Item> displayItemList(){
        ListView<Item> list = new ListView<>();
        list.setEditable(false);
        list.setCellFactory(thing -> new ListCell<>() {
                    private final ImageView icon = new ImageView();
                    {
                        icon.setFitHeight(50);
                        icon.setFitWidth(50);
                    }
                    @Override
                    protected void updateItem(Item item, boolean empty) {
                        super.updateItem(item, empty);
                        if(item == null || empty)
                            setGraphic(null);
                        else {
                            icon.setImage(Item.getItemIcon(item.getName()));
                            setGraphic(icon);
                        }
                    }
                }
        );
        list.setOrientation(Orientation.HORIZONTAL);
        return list;
    }
}