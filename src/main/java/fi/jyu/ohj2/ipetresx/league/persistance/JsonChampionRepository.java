package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Champion;

import java.util.*;
import java.nio.file.Path;

import tools.jackson.core.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Handles loading from a json for a Champion List.<br>
 * Used exclusively for loading, since champion addition (saving) is not needed.<br>
 * Asks for a path to the json file.
 */
public class JsonChampionRepository implements ChampionRepository{
    private final Path path;

    public JsonChampionRepository(Path path){
        this.path = path;
    }

    /**
     * Loads the current list of champions into a list.
     * @param champions The (empty) list of champions.
     * @throws RepositoryException if the data is malformed/missing.
     */
    @Override
    public void load(List<Champion> champions) throws RepositoryException{
        try{
            ObjectMapper mapper = new ObjectMapper();
            List<Champion> copy = mapper.readValue(path, new TypeReference<>() {});
            if(copy != null && !copy.isEmpty()){
                champions.clear();
                champions.addAll(copy);
            }
        }
        catch (JacksonException e){
            throw new RepositoryException(e.getMessage());
        }
    }

    /**
     * Static function that directly loads the current list of champions into a list.
     * @param champions The (empty) list of champions.
     */
    public static void loadChampions(List<Champion>champions){
        JsonChampionRepository championRepository = new JsonChampionRepository(Path.of(
                "src/main/java/fi/jyu/ohj2/ipetresx/league/Data/champions.json"
        ));

        try {
            championRepository.load(champions);
        } catch (RepositoryException e) {
            IO.println(e.getMessage());
        }
    }
}
