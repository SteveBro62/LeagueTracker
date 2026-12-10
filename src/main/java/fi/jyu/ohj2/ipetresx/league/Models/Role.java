package fi.jyu.ohj2.ipetresx.league.Models;

import fi.jyu.ohj2.ipetresx.league.App;
import javafx.scene.image.Image;

import java.util.Objects;

/**
 * Represents the role that one must play in a game.
 */
public enum Role {
    Top, Jungle, Mid, Bot, Support;
    public static Image getRoleIcon(Role role){
        String path = "Icons/roles/" + role.toString().toLowerCase() + ".png";
        return new Image(Objects.requireNonNull(App.class.getResourceAsStream(path)));
    }
}
