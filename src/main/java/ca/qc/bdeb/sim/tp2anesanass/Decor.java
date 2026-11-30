package ca.qc.bdeb.sim.tp2anesanass;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

// élément de décor en bas de l'écran, il ne bouge pas
public class Decor extends ObjetDuJeu {
    public static final double LARGEUR = 80;
    private static final double HAUTEUR = 119;
    private static final double DEPASSEMENT_BAS = 10; // dépasse un peu sous le bas de l'écr

    private static final Image[] IMAGES = new Image[6];// les 6 images possibles
    // charge decor1 à decor6 une seule fois
    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("decor" + (i + 1) + ".png");
        }
    }
    // placé en bas à la position x, avec une image au hasard
    public Decor(double x) {
        super(new Point2D(x, MainJavaFX.HAUTEUR - HAUTEUR + DEPASSEMENT_BAS),
                new Point2D(LARGEUR, HAUTEUR),
                IMAGES[Hasard.entierEntre(0, IMAGES.length - 1)]);
    }

    @Override
    public void update(double deltaTemps) {
        // rien à faire, le décor reste en place
    }
}
