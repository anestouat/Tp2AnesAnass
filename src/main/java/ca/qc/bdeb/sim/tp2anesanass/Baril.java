package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

// baril qui monte et descend sur toute la hauteur de l'écran, gontrand peut l'ouvrir
public class Baril extends ObjetDuJeu {
    private static final double LARGEUR = 70, HAUTEUR = 83;
    private static final double PERIODE = 3; // secondes pour une oscillation complète

    private static final Image IMAGE_FERME = new Image("baril.png");
    private static final Image IMAGE_OUVERT = new Image("baril-ouvert.png");


    private double tempsTotal = 0;// temps écoulé, sert au mouvement
    private boolean ouvert = false;// vrai une fois touché par gontrand
    // placé à un x au hasard dans le niveau, le y est calculé tout de suite
    public Baril() {
        super(new Point2D(xAuHasard(), 0), new Point2D(LARGEUR, HAUTEUR), IMAGE_FERME);
        calculerY();
    }
    // entre 1/5 et 4/5 du niveau, loin des bords
    private static double xAuHasard() {
        return Hasard.entre(Partie.LARGEUR_NIVEAU / 5, Partie.LARGEUR_NIVEAU * 4 / 5);
    }

    @Override
    public void update(double deltaTemps) {
        // il bouge seulement en y
        tempsTotal += deltaTemps;
        calculerY();
    }
    // oscille avec un sinus entre le haut et le bas de l'écran

    private void calculerY() {
        double demiHauteur = (MainJavaFX.HAUTEUR - HAUTEUR) / 2;
        double y = oscillation(demiHauteur, PERIODE, tempsTotal) + demiHauteur;
        position = new Point2D(position.getX(), y);
    }
    // passe à l'image du baril ouvert
    public void ouvrir() {
        ouvert = true;
        image = IMAGE_OUVERT;
    }

    public boolean estOuvert() {
        return ouvert;
    }
}