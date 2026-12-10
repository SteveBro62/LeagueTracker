package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Item;
import java.util.*;
import java.nio.file.Path;
import tools.jackson.core.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

/**
 * Handles loading from a json for an Item List.<br>
 * Used exclusively for loading, since item addition (saving) is not needed.<br>
 * Asks for a path to the json file.
 */
public class JsonItemRepository implements ItemRepository{
    private final Path path;

    public JsonItemRepository(Path path){
        this.path = path;
    }

    /**
     * Loads the current list of items into a list.
     * @param items The (empty) list of items.
     * @throws RepositoryException if the data is malformed/missing.
     */
    @Override
    public void load(List<Item> items) throws RepositoryException{
        try{
            ObjectMapper mapper = new ObjectMapper();
            List<Item> copy = mapper.readValue(path, new TypeReference<>() {});
            if(copy != null && !copy.isEmpty()){
                items.clear();
                items.addAll(copy);
            }
        }
        catch (JacksonException e){
            throw new RepositoryException(e.getMessage());
        }
    }

    /**
     * Static function that directly loads the current list of items into a list.
     * @param items The (empty) list of items.
     */
    public static void loadItems(List<Item> items){
        JsonItemRepository itemRepository = new JsonItemRepository(Path.of(
                "src/main/java/fi/jyu/ohj2/ipetresx/league/Data/items.json"
        ));

        try {
            itemRepository.load(items);
        } catch (RepositoryException e) {
            IO.println(e.getMessage());
        }
    }
}
