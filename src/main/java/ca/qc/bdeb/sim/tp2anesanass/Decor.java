package ca.qc.bdeb.sim.tp2anesanass;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;


public class Decor extends ObjetDuJeu {
    public static final double LARGEUR = 80;
    private static final double HAUTEUR = 119;
    private static final double DEPASSEMENT_BAS = 10;

    private static final Image[] IMAGES = new Image[6];

    static {
        for (int i = 0; i < IMAGES.length; i++) {
            IMAGES[i] = new Image("decor" + (i + 1) + ".png");
        }
    }

    public Decor(double x) {
        super(new Point2D(x, MainJavaFX.HAUTEUR - HAUTEUR + DEPASSEMENT_BAS),
                new Point2D(LARGEUR, HAUTEUR),
                IMAGES[Hasard.entierEntre(0, IMAGES.length - 1)]);
    }

    @Override
    public void update(double deltaTemps) {

    }
}
