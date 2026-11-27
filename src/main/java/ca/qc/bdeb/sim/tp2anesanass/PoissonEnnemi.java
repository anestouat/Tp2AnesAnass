package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

public class PoissonEnnemi extends ObjetDuJeu {

    public static final double CHARGE = -900;


    private static final double RATIO_LARGEUR_HAUTEUR = 120.0 / 104.0;
    private static final double ACCELERATION_X = -500; // vers la gauche

    private static final Image[] IMAGES = new Image[5];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("poisson" + (i + 1) + ".png");
        }
    }


    public PoissonEnnemi(double x, int niveau) {
        super(new Point2D(x, yAuHasard()), tailleAuHasard(), imageAuHasard());

        double vitesseX = -(100 * Math.pow(niveau, 0.33) + 200); // vers la gauche
        double vitesseY = Hasard.entre(0, 100) * Hasard.signe(); // vers le haut ou le bas
        velocite = new Point2D(vitesseX, vitesseY);
        acceleration = new Point2D(ACCELERATION_X, 0);
    }



    private static double yAuHasard() {
        return Hasard.entre(MainJavaFX.HAUTEUR / 5, MainJavaFX.HAUTEUR * 4 / 5);
    }

    private static Point2D tailleAuHasard() {
        double hauteur = Hasard.entre(50, 120);
        double largeur = hauteur * RATIO_LARGEUR_HAUTEUR; // garde les proportions de l'image
        return new Point2D(largeur, hauteur);
    }

    public static Image imageAuHasard() {
        return IMAGES[Hasard.entierEntre(0, IMAGES.length - 1)];
    }
}