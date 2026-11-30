package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

// projectile qui monte et descend en vagues en avançant
public class Hippocampe extends Projectile {
    private static final Image IMAGE = new Image("hippocampe.png");
    private static final double VITESSE = 500;

    private final double amplitude; // de combien il monte et descend
    private final double periode;// secondes pour une vague complète
    private final double yInitial;// hauteur de départ, centre de la vague
    private double tempsTotal = 0;// temps depuis le tir
    public Hippocampe(Point2D centre) {
        super(centre, 20, 36, IMAGE);
        // avance vers la droite, la vague se fait dans update
        velocite = new Point2D(VITESSE, 0);
        // chaque hippocampe a sa propre vague, vers le haut ou le bas au début
        amplitude = Hasard.entre(30, 60) * Hasard.signe();
        periode = Hasard.entre(1.0, 3.0);
        yInitial = position.getY();
    }

    @Override
    public void update(double deltaTemps) {
        // avance normalement vers la droite
        super.update(deltaTemps);

// remplace le y par une oscillation autour de la hauteur de départ
        tempsTotal += deltaTemps;
        double y = oscillation(amplitude, periode, tempsTotal) + yInitial;
        position = new Point2D(position.getX(), y);
    }
}