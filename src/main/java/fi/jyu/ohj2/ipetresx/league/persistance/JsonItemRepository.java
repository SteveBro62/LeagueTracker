package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Item;
import java.util.*;
import java.nio.file.Path;
import tools.jackson.core.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonItemRepository implements ItemRepository{
    private final Path path;

    public JsonItemRepository(Path path){
        this.path = path;
    }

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
}
