package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;


public class EtoileDeMer extends Projectile {
    private static final Image IMAGE = new Image("etoile.png");
    private static final double VITESSE = 800;
    // projectile de base, file tout droit vers la droite
    public EtoileDeMer(Point2D centre) {
        super(centre, 36, 35, IMAGE);
        // vitesse horizontale seulement
        velocite = new Point2D(VITESSE, 0);
    }
}