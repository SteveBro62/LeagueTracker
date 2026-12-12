package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.persistance.GameRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.RepositoryException;
import javafx.beans.Observable;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;

/**
 * Represents a collection of Game objects.<br>
 * Requires an object whose class implements GameRepository for handling saving/loading.<br>
 * Handles rating updates.
 */
public class GameCollection {
    // add extractor to Game List !!!
    private final ObservableList<Game> games = FXCollections.observableArrayList(game -> new Observable[]{
            game.getItems(),
            game.roleProperty(),
            game.assistsProperty(),
            game.championProperty(),
            game.deathsProperty(),
            game.killsProperty(),
            game.wonProperty(),
            game.matchupProperty(),
            game.lengthProperty()
    });
    private final GameRepository repo;

    // Constructor
    public GameCollection(GameRepository repo) {
        this.repo = repo;
        try{
            for(Game game : repo.load()){
                game.calculateScore();
                games.add(game);
            }
        }
        catch (RepositoryException e){
            IO.println(e.getMessage());
        }
        games.addListener( (ListChangeListener<? super Game>) change -> {
                    while (change.next()){
                        if (change.wasUpdated()) {
                            change.getList().subList(change.getFrom(), change.getTo()).forEach(Game::calculateScore);
                        }
                }
            save();
        });
    }

    // Getter
    public ObservableList<Game> getGames() {
        return games;
    }

    // Add a game
    public void addGame(Game game) {
        try {
            game.calculateScore();
        }
        catch (NullPointerException e){
            throw new RuntimeException(e);
        }
        games.addFirst(game);
    }

    // Delete a game
    public void deleteGame(Game game) {
        games.remove(game);
    }

    public void save(){
        try {
            repo.save(games);
        }
        catch (RepositoryException e){
            IO.println(e.getMessage());
        }
    }
}