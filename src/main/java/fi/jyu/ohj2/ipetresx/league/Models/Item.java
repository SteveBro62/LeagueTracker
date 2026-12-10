package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.util.*;

import java.util.List;

/**
 * Represents the items that one can purchase in-game.<br>
 * Each item also has some uniqueness category, and a list of classes that should buy
 * it / it should be bought against.<br>
 * All items can be found in "Data/items.json"
 */
public class Item {
    private String name;
    private int gold;
    private Unique uniqueness;
    private final List<String> goodAgainst = new ArrayList<>();
    private final List<String> goodFor = new ArrayList<>();

    // Constructor
    public Item(String name, int gold, List<String> goodAgainst, List<String> goodFor, Unique uniqueness) {
        this.name = name;
        this.gold = gold;
        if(goodAgainst != null && !goodAgainst.isEmpty()) {
            this.goodAgainst.addAll(goodAgainst);
        }
        if(goodFor != null && !goodFor.isEmpty()) {
            this.goodFor.addAll(goodFor);
        }
        this.uniqueness = uniqueness;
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

    public List<String> getGoodFor(){
        return goodFor;
    }

    public Unique getUniqueness(){
        return uniqueness;
    }

    public void setName(String name){
        this.name = name;
    }

    public void setGold(int gold){
        this.gold = gold;
    }

    public void setUniqueness(Unique uniqueness) {
        this.uniqueness = uniqueness;
    }

    public void setGoodAgainst(List<String> classes){
        if(classes != null && !classes.isEmpty()) {
            goodAgainst.addAll(classes);
        }
    }

    public void setGoodFor(List<String> classes){
        if(classes != null && !classes.isEmpty()){
            goodFor.addAll(classes);
        }
    }

    /**
     * A static function that returns a ready-to-use Image node displaying the icon of an item.
     * @param name The name of the item.
     * @return The Image node displaying the icon.
     */
    public static Image getItemIcon(String name){
        String path = "Icons/items/" + name + ".png";
        return new Image(Objects.requireNonNull(App.class.getResourceAsStream(path)));
    }

    /**
     * A static function that returns a ready-to-use ListView that can display item icons.<br>
     * Produces underlying Image nodes from the item names.<br>
     * The list is by default horizontally orientated.
     * @return A ListView for displaying item icons.
     */
    public static ListView<Item> displayItemList(){
        ListView<Item> list = new ListView<>();
        list.setEditable(false);
        list.setCellFactory(_ -> new ListCell<>() {
                    private final ImageView icon = new ImageView();
                    private final StackPane frame = new StackPane(icon);
                    {
                        setAlignment(Pos.CENTER);
                        icon.setFitHeight(35);
                        icon.setFitWidth(35);
                        setPadding(new Insets(2));
                        frame.setBorder(new Border(new BorderStroke(Paint.valueOf(Color.BLACK.toString()),
                                BorderStrokeStyle.SOLID, new CornerRadii(2), new BorderWidths(1.5))));
                        frame.setMaxSize(36, 36);
                    }
                    @Override
                    protected void updateItem(Item item, boolean empty) {
                        super.updateItem(item, empty);
                        if(item == null || empty)
                            setGraphic(null);
                        else {
                            icon.setImage(Item.getItemIcon(item.getName()));
                            setGraphic(frame);
                        }
                    }
                }
        );
        list.setOrientation(Orientation.HORIZONTAL);
        return list;
    }
}