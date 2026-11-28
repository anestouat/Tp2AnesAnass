package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;


public class Hippocampe extends Projectile {
    private static final Image IMAGE = new Image("hippocampe.png");
    private static final double VITESSE = 500;

    private final double amplitude;
    private final double periode;
    private final double yInitial;
    private double tempsTotal = 0;
    public Hippocampe(Point2D centre) {
        super(centre, 20, 36, IMAGE);
        velocite = new Point2D(VITESSE, 0);

        amplitude = Hasard.entre(30, 60) * Hasard.signe();
        periode = Hasard.entre(1.0, 3.0);
        yInitial = position.getY();
    }

    @Override
    public void update(double deltaTemps) {

        super.update(deltaTemps);


        tempsTotal += deltaTemps;
        double y = oscillation(amplitude, periode, tempsTotal) + yInitial;
        position = new Point2D(position.getX(), y);
    }
}