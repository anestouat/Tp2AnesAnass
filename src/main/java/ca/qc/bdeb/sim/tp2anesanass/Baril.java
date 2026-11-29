package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;


public class Baril extends ObjetDuJeu {
    private static final double LARGEUR = 70, HAUTEUR = 83;
    private static final double PERIODE = 3; // secondes pour une oscillation complète

    private static final Image IMAGE_FERME = new Image("baril.png");
    private static final Image IMAGE_OUVERT = new Image("baril-ouvert.png");


    private double tempsTotal = 0;
    private boolean ouvert = false;

    public Baril() {
        super(new Point2D(xAuHasard(), 0), new Point2D(LARGEUR, HAUTEUR), IMAGE_FERME);
        calculerY();
    }

    private static double xAuHasard() {
        return Hasard.entre(Partie.LARGEUR_NIVEAU / 5, Partie.LARGEUR_NIVEAU * 4 / 5);
    }

    @Override
    public void update(double deltaTemps) {

        tempsTotal += deltaTemps;
        calculerY();
    }


    private void calculerY() {
        double demiHauteur = (MainJavaFX.HAUTEUR - HAUTEUR) / 2;
        double y = oscillation(demiHauteur, PERIODE, tempsTotal) + demiHauteur;
        position = new Point2D(position.getX(), y);
    }

    public void ouvrir() {
        ouvert = true;
        image = IMAGE_OUVERT;
    }

    public boolean estOuvert() {
        return ouvert;
    }
}