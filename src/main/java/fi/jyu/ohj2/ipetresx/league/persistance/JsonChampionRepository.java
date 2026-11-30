package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Champion;

import java.util.*;
import java.nio.file.Path;

import fi.jyu.ohj2.ipetresx.league.Models.Item;
import tools.jackson.core.*;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

public class JsonChampionRepository implements ChampionRepository{
    private final Path path;

    public JsonChampionRepository(Path path){
        this.path = path;
    }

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
}
