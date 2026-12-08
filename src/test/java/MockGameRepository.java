import fi.jyu.ohj2.ipetresx.league.Models.Game;
import fi.jyu.ohj2.ipetresx.league.persistance.GameRepository;

import java.util.ArrayList;
import java.util.List;

public class MockGameRepository implements GameRepository {
    private final List<Game> games = new ArrayList<>();

    @Override
    public void save(List<Game> games){
        this.games.clear();
        for(Game game : games){
            Game copy = new Game();
            copy.setAssists(game.getAssists());
            copy.setKills(game.getKills());
            copy.setDeaths(game.getDeaths());
            copy.setLength(game.getLength());
            copy.setRole(game.getRole());
            copy.setChampion(game.getChampion());
            copy.setMatchup(game.getMatchup());
            copy.setWon(game.getWon());
            copy.setItems(game.getItems());
            this.games.add(copy);
        }
    }

    @Override
    public List<Game> load(){
        return games;
    }
}
