package ca.qc.bdeb.sim.tp2anesanass;
import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;

// projectile attiré par les poissons, comme une charge dans un champ électrique
public class BoiteSardines extends Projectile {
    private static final Image IMAGE = new Image("sardines.png");

    private static final double CHARGE = 900;      // charge de la boîte (positive)
    private static final double MASSE = 1;
    private static final double VITESSE_MAX = 400; // module maximal de la vitesse


    private static final double K = 1000;// constante de la loi de coulomb du jeu

    public BoiteSardines(Point2D centre) {
        super(centre, 35, 29, IMAGE);

    }

    @Override
    public void update(double deltaTemps, ArrayList<PoissonEnnemi> poissons) {
        // champ électrique des poissons à l'endroit de la boîte
        Point2D champ = champElectrique(poissons, getCentre());


        // F = qE puis a = F/m
        Point2D force = champ.multiply(CHARGE);
        acceleration = force.multiply(1 / MASSE);

        // met à jour la vitesse et la position
        updatePhysique(deltaTemps);

        limiterVitesse();
        rebondirEnHautEtEnBas();
    }

    // ramène la vitesse au max si elle le dépasse
    private void limiterVitesse() {
        if (velocite.magnitude() > VITESSE_MAX) {
            velocite = velocite.normalize().multiply(VITESSE_MAX);
        }
    }
// rebondit sur le haut et le bas de l'écran

    private void rebondirEnHautEtEnBas() {
        if (getHaut() < 0) {
            position = new Point2D(position.getX(), 0);
            velocite = new Point2D(velocite.getX(), Math.abs(velocite.getY()));  // vers le bas
        } else if (getBas() > MainJavaFX.HAUTEUR) {
            position = new Point2D(position.getX(), MainJavaFX.HAUTEUR - taille.getY());
            velocite = new Point2D(velocite.getX(), -Math.abs(velocite.getY())); // vers le haut
        }
    }

    // somme des champs de tous les poissons au point donné
    public static Point2D champElectrique(ArrayList<PoissonEnnemi> poissons, Point2D position) {
        Point2D champTotal = Point2D.ZERO;

        for (PoissonEnnemi poisson : poissons) {
            // vecteur qui part du poisson vers le point
            Point2D poissonVersPoint = position.subtract(poisson.getCentre());

            // distance minimale de 1 pour éviter la division par zéro
            double distance = Math.max(poissonVersPoint.magnitude(), 1);
            // E = kq/r²
            double module = K * PoissonEnnemi.CHARGE / (distance * distance);
            Point2D direction = poissonVersPoint.normalize();

            // on additionne les champs de chaque poisson
            champTotal = champTotal.add(direction.multiply(module));
        }

        return champTotal;
    }
}