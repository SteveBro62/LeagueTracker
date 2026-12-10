package fi.jyu.ohj2.ipetresx.league.Models;

/**
 * Represents the difficulty of playing a certain champion.
 */
public enum Difficulty {
    Easy(1.0), Medium(1.5), Hard(2.2);

    private final double value;

    Difficulty(double value){
        this.value = value;
    }

    public double getValue(){
        return value;
    }
}
