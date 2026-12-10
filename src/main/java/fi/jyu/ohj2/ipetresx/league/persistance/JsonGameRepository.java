package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Game;
import tools.jackson.core.JacksonException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.nio.file.Path;
import java.util.List;

/**
 * Handles loading from / saving to a json for a List of Game objects.<br>
 * Asks for a path to the json file.
 */
public class JsonGameRepository implements GameRepository{
    private final Path path;

    public JsonGameRepository(Path path){
        this.path = path;
    }

    /**
     * Reads the json and returns a List of Game objects.
     * @throws RepositoryException if the data is malformed/missing.
     */
    @Override
    public List<Game> load() throws RepositoryException{
        try{
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(path, new TypeReference<>() {});
        }
        catch (JacksonException e){
            throw new RepositoryException(e.getMessage());
        }
    }

    /**
     * Saves a list of games to a json file.
     * @param games The list of games to be saved.
     * @throws RepositoryException if the data is malformed.
     */
    @Override
    public void save(List<Game> games) throws RepositoryException {
        try{
            ObjectMapper mapper = new ObjectMapper();
            mapper.writeValue(path, games);
        }
        catch (JacksonException e){
            throw new RepositoryException(e.getMessage());
        }
    }
}