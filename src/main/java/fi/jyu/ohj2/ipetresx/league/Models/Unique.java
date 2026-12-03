package fi.jyu.ohj2.ipetresx.league.Models;

public enum Unique {
    Boots(15), Unique(10), Hydra(10), Lifeline(15), Fatality(20),
    Blight(20), Tear(10), Support(5), Jungle(5), Immolate(10), Spellblade(10),
    Stasis(20), Eternity(10), Annul(10), Dirk(5), Starter(5), Glory(10);
    private final int value;

    Unique(int value){
        this.value = value;
    }

    public int getValue(){
        return value;
    }
}
