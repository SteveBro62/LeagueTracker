package fi.jyu.ohj2.ipetresx.league.persistance;

import fi.jyu.ohj2.ipetresx.league.Models.Champion;
import fi.jyu.ohj2.ipetresx.league.Models.Item;

import java.util.List;

public interface ChampionRepository {
    void load(List<Champion> champions) throws RepositoryException;
}
