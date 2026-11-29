package ca.qc.bdeb.sim.tp2anesanass;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;


public class BoiteSardines extends Projectile {
    private static final Image IMAGE = new Image("sardines.png");

    private static final double CHARGE = 900;      // charge de la boîte (positive)
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400; // module maximal de la vitesse


    private static final double K = 1000;

    public BoiteSardines(Point2D centre) {
        super(centre, 35, 29, IMAGE);

    }

    @Override
    public void update(double deltaTemps, ArrayList<PoissonEnnemi> poissons) {

        Point2D champ = champElectrique(poissons, getCentre());


        Point2D force = champ.multiply(CHARGE);
        acceleration = force.multiply(1 / MASSE);


        updatePhysique(deltaTemps);

        limiterVitesse();
        rebondirEnHautEtEnBas();
    }


    private void limiterVitesse() {
        if (velocite.magnitude() > VITESSE_MAX) {
            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }
    }


    private void rebondirEnHautEtEnBas() {
        if (getHaut() < 0) {
            position = new Point2D(position.getX(), 0);
            velocite = new Point2D(velocite.getX(), Math.abs(velocite.getY()));  // vers le bas
        } else if (getBas() > MainJavaFX.HAUTEUR) {
            position = new Point2D(position.getX(), MainJavaFX.HAUTEUR - taille.getY());
            velocite = new Point2D(velocite.getX(), -Math.abs(velocite.getY())); // vers le haut
        }
    }


    public static Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D position) {
        Point2D champTotal = Point2D.ZERO;

        for (PoissonEnnemi poisson : poissons) {
            Point2D poissonVersPoint = position.subtract(poisson.getCentre());


            double distance = Math.max(poissonVersPoint.magnitude(), 1);

            double module = K * PoissonEnnemi.CHARGE / (distance * distance);
            Point2D direction = poissonVersPoint.normalize();

            champTotal = champTotal.add(direction.multiply(module));
        }

        return champTotal;
    }
}