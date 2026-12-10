package fi.jyu.ohj2.ipetresx.league.Models;

/**
 * Represents the possible unique categories that an item might belong to. <br>
 * One cannot possess two items belonging to the same non-null category. <br>
 * "Unique" is the only exception, being a stand-in for normal legendary items.
 */
public enum Unique {
    Boots(20), Unique(15), Hydra(15), Lifeline(20), Fatality(25),
    Blight(25), Tear(15), Support(10), Jungle(10), Immolate(15), Spellblade(15),
    Stasis(25), Eternity(15), Annul(10), Dirk(10), Starter(10), Glory(15);
    private final double value;

    Unique(double value){
        this.value = value;
    }

    public double getValue(){
        return value;
    }
}
