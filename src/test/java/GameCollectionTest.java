import fi.jyu.ohj2.ipetresx.league.Models.*;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonChampionRepository;
import fi.jyu.ohj2.ipetresx.league.persistance.JsonItemRepository;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameCollectionTest {
    private final List<Champion> championCollection = new ArrayList<>();
    private final List<Item> itemCollection = new ArrayList<>();
    {
        JsonChampionRepository.loadChampions(championCollection);
        JsonItemRepository.loadItems(itemCollection);
    }
    @Test
    void gameIsAdded(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        assertEquals(1, games.getGames().size(), "Game should be added");
    }

    @Test
    void gameIsRemoved(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        Game game = new Game();
        games.addGame(game);
        games.deleteGame(game);
        assertEquals(0, games.getGames().size(), "Game should be removed");
    }
    
    @Test
    void orderIsKeptWhenAddingGames(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        Game game = new Game();
        game.setDeaths(10);
        games.addGame(game);
        game = new Game();
        game.setAssists(10);
        games.addGame(game);
        assertEquals(10, games.getGames().getFirst().getDeaths(), "Games are in order");
        assertEquals(10, games.getGames().getLast().getAssists(), "Games are in order");
    }

    @Test
    void duplicateGamesAreAdded(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        Game game = new Game();
        game.setAssists(10);
        games.addGame(game);
        games.addGame(game);
        assertEquals(2, games.getGames().size(), "Duplicate should be added");
    }

    @Test
    void updatesAreKept(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        games.getGames().getFirst().setLength(100);
        games.getGames().getFirst().setWon(true);
        games.getGames().getFirst().setKills(10);
        games.getGames().getFirst().setDeaths(9);
        games.getGames().getFirst().setAssists(8);
        games.getGames().getFirst().setMatchup(championCollection.getFirst());
        games.getGames().getFirst().setChampion(championCollection.getFirst());
        games.getGames().getFirst().setRole(Role.Top);
        games.getGames().getFirst().setItems(List.of(itemCollection.getFirst(), itemCollection.getLast()));
        Game game = games.getGames().getFirst();
        assertEquals(100, game.getLength(), "Length should be updated");
        assertEquals(10, game.getKills(), "Kills should be updated");
        assertEquals(9, game.getDeaths(), "Deaths should be updated");
        assertEquals(8, game.getAssists(), "Assists should be updated");
        assertTrue(game.getWon(), "Won should be updated");
        assertEquals(Role.Top, game.getRole(), "Length should be updated");
        assertEquals(championCollection.getFirst(), game.getChampion(), "Champion should be updated");
        assertEquals(championCollection.getFirst(), game.getMatchup(), "Matchup should be updated");
        assertEquals(List.of(itemCollection.getFirst(), itemCollection.getLast()), game.getItems(), "Items should be updated");
    }

    @Test
    void behaviourIsNotSharedBetweenDupes(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        games.addGame(new Game());
        games.getGames().getFirst().setDeaths(10);
        assertEquals(0, games.getGames().getLast().getDeaths(), "Behaviour should not be shared between dupes");
    }

    @Test
    void gameIsSaved(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        assertEquals(1, repo.load().size(), "Game should be saved");
    }

    @Test
    void gamesAreSavedAfterAddingGames(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        games.addGame(new Game());
        assertEquals(2, repo.load().size(), "Games should be saved");
    }

    @Test
    void loadingWorks(){
        MockGameRepository repo = new MockGameRepository();
        Game game = new Game();
        game.setDeaths(10);
        repo.save(List.of(game, new Game()));
        GameCollection games = new GameCollection(repo);
        assertEquals(2, games.getGames().size(), "Loading multiple games should work");
        assertEquals(10, games.getGames().getFirst().getDeaths(), "Loading should keep game states");
    }

    @Test
    void gameStateIsSavedAfterUpdates(){
        MockGameRepository repo = new MockGameRepository();
        GameCollection games = new GameCollection(repo);
        games.addGame(new Game());
        games.getGames().getFirst().setAssists(10);
        assertEquals(10, repo.load().getFirst().getAssists(), "Game state should be saved");
    }
}
