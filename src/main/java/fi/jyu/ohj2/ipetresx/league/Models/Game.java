package fi.jyu.ohj2.ipetresx.league.Models;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;

public class Game {
    private final ObjectProperty<Champion> champion = new SimpleObjectProperty<>();
    private final ObjectProperty<Champion> matchup = new SimpleObjectProperty<>();

    private final IntegerProperty kills = new SimpleIntegerProperty();
    private final IntegerProperty deaths = new SimpleIntegerProperty();
    private final IntegerProperty assists = new SimpleIntegerProperty();
    private final IntegerProperty length = new SimpleIntegerProperty();

    private final ObjectProperty<Role> role = new SimpleObjectProperty<>();
    private final ObservableList<Item> items = FXCollections.observableArrayList();
    private final BooleanProperty won = new SimpleBooleanProperty();
    private final IntegerProperty rating = new SimpleIntegerProperty();

    // Constructor
    public Game(Champion champion, Champion matchup, int kills, int deaths, int assists, int length, Role role, List<Item> items, boolean won) {
        this();
        setChampion(champion);
        setMatchup(matchup);
        setKills(kills);
        setDeaths(deaths);
        setAssists(assists);
        setRole(role);
        setItems(items);
        setWon(won);
        setLength(length);
        calculateScore();
    }

    public Game(){
        kills.setValue(0);
        deaths.setValue(0);
        assists.setValue(0);
        rating.setValue(Integer.MAX_VALUE);
    }

    // Getters
    public Champion getChampion() {
        return champion.get();
    }

    public Champion getMatchup() {
        return matchup.get();
    }

    public int getKills() {
        return kills.get();
    }

    public int getDeaths() {
        return deaths.get();
    }

    public int getAssists() {
        return assists.get();
    }

    public int getLength(){
        return length.get();
    }

    public Role getRole() {
        return role.get();
    }

    public ObservableList<Item> getItems() {
        return items;
    }

    public boolean getWon() {
        return won.get();
    }

    public double getRating() {
        return rating.get();
    }

    // Setters
    public void setChampion(Champion champion) {
        this.champion.setValue(champion);
    }

    public void setMatchup(Champion matchup) {
        this.matchup.setValue(matchup);
    }

    public void setKills(int kills) {
        this.kills.setValue(kills);
    }

    public void setDeaths(int deaths) {
        this.deaths.setValue(deaths);
    }

    public void setAssists(int assists) {
        this.assists.setValue(assists);
    }

    public void setLength(int length){
        this.length.setValue(length);
    }

    public void setRole(Role role) {
        this.role.setValue(role);
    }

    public void setItems(List<Item> items) {
        if(items != null && !items.isEmpty()){
            this.items.clear();
            this.items.addAll(items);
        }
    }

    public void setWon(boolean won) {
        this.won.setValue(won);
    }

    public void setRating(double rating) {
        this.rating.setValue(rating);
    }

    public  ObjectProperty<Champion> championProperty(){
        return champion;
    }

    public  ObjectProperty<Champion> matchupProperty(){
        return matchup;
    }

    public  IntegerProperty killsProperty(){
        return kills;
    }

    public  IntegerProperty deathsProperty(){
        return deaths;
    }

    public  IntegerProperty assistsProperty(){
        return assists;
    }

    public IntegerProperty lengthProperty(){
        return length;
    }

    public  BooleanProperty wonProperty(){
        return won;
    }

    public  ObjectProperty<Role> roleProperty(){
        return role;
    }

    public IntegerProperty ratingProperty(){
        return rating;
    }

    public void calculateScore() {
        try {
            double modifier = getChampion().difficultyCoefficient() * getMatchup().difficultyCoefficient();
            if (getWon())
                modifier *= 1.75;
            else
                modifier *= 0.75;
            double kdaModifier;
            kdaModifier = (1.0 + getAssists() + getKills()) / (1.0 * getDeaths() + 1);
            modifier *= kdaModifier;
            double itemScore;
            double baseScore = 10;
            for (Item item : items) {
                if (item.getUniqueness() == null)
                    itemScore = 5;
                else
                    itemScore = item.getUniqueness().getValue();
                for (String champClass : getChampion().getClasses()) {
                    if (item.getGoodFor().contains(champClass)) {
                        itemScore *= 2;
                        break;
                    }
                }
                for (String champClass : getMatchup().getClasses()) {
                    if (item.getGoodAgainst().contains(champClass)) {
                        itemScore *= 2;
                        break;
                    }
                }
                baseScore += itemScore;
            }
            setRating(Math.max(Math.ceil(Math.log(modifier * baseScore)), 1));
        }
        catch (NullPointerException e){
            IO.println(e.getMessage());
        }
    }
}