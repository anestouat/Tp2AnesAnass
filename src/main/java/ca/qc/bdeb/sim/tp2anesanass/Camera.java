package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;

// décale l'affichage pour suivre gontrand dans le niveau
public class Camera {

    private double x = 0; // bord gauche de l'écran dans le monde

    public double getX() {
        return x;
    }

    // convertit une position du monde en position à l'écran
    public Point2D coordoEcran(Point2D positionMonde) {
        return positionMonde.subtract(x, 0);
    }
    // suit gontrand vers la droite seulement
    public void suivre(Gontrand gontrand) {
        // gontrand reste dans le cinquième gauche de l'écran
        double xVoulu = gontrand.getGauche() - MainJavaFX.LARGEUR / 5;

// jamais de retour vers la gauche
        x = Math.max(x, xVoulu);

        // reste dans les limites du niveau
        x = Math.clamp(x, 0, Partie.LARGEUR_NIVEAU - MainJavaFX.LARGEUR);
    }

    // vrai si l'objet est complètement hors de l'écran
    public boolean estHorsEcran(ObjetDuJeu objet) {
        return objet.getDroite() < x
                || objet.getGauche() > x + MainJavaFX.LARGEUR
                || objet.getBas() < 0
                || objet.getHaut() > MainJavaFX.HAUTEUR;
    }

    // vrai si le point est dans la largeur de l'écran
    public boolean estVisible(Point2D positionMonde) {
        return positionMonde.getX() >= x && positionMonde.getX() <= x + MainJavaFX.LARGEUR;
    }
}
