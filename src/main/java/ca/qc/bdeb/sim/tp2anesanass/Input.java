package ca.qc.bdeb.sim.tp2anesanass;

import javafx.scene.input.KeyCode;

import java.util.HashSet;
import java.util.Set;


public class Input {

    private static final Set<KeyCode> touchesAppuyees = new HashSet<>();
    // touches enfoncées en ce moment
    private static final Set<KeyCode> nouvellesTouches = new HashSet<>();
// touches enfoncées pas encore consommées

    private Input() {}// pas d'instance, que des méthodes statiques
    // appelée quand une touche est enfoncée ou relâchée
    public static void setKeyPressed(KeyCode code, boolean appuie) {
        if (appuie) {
            // add donne vrai seulement si elle n'était pas déjà enfoncée
            if (touchesAppuyees.add(code)) {
                nouvellesTouches.add(code);
            }
        } else {
            touchesAppuyees.remove(code);
        }
    }

    // vrai tant que la touche est maintenue
    public static boolean isKeyPressed(KeyCode code) {
        return touchesAppuyees.contains(code);
    }


    // vrai une seule fois par appui, le remove la consomme
    public static boolean vientDEtreAppuyee(KeyCode code) {
        return nouvellesTouches.remove(code);
    }

    // oublie toutes les touches
    public static void vider() {
        touchesAppuyees.clear();
        nouvellesTouches.clear();
    }
}
