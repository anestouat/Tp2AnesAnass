package ca.qc.bdeb.sim.tp2anesanass;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;


public enum TypeProjectile {
    ETOILE("etoile.png"),
    HIPPOCAMPES("hippocampe.png"),
    SARDINES("sardines.png");


    private final Image icone;

    TypeProjectile(String fichierIcone) {
        this.icone = new Image(fichierIcone);
    }

    public Image getIcone() {
        return icone;
    }


    public ArrayList<Projectile> creer(Point2D centre) {
        ArrayList<Projectile> projectiles = new ArrayList<>();

        switch (this) {
            case ETOILE -> projectiles.add(new EtoileDeMer(centre));
            case HIPPOCAMPES -> {
                for (int i = 0; i < 3; i++) {
                    projectiles.add(new Hippocampe(centre));
                }
            }
            case SARDINES -> projectiles.add(new BoiteSardines(centre));
        }

        return projectiles;
    }


    public static TypeProjectile auHasardSauf(TypeProjectile actuel) {
        TypeProjectile[] types = values();
        TypeProjectile choix;
        do {
            choix = types[Hasard.entierEntre(0, types.length - 1)];
        } while (choix == actuel);
        return choix;
    }
}