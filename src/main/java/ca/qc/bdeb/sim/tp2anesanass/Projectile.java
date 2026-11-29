package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.image.Image;

import java.util.ArrayList;


public abstract class Projectile extends ObjetDuJeu {

    public Projectile(Point2D centre, double largeur, double hauteur, Image image) {

        super(centre.subtract(largeur / 2, hauteur / 2), new Point2D(largeur, hauteur), image);
    }


    public void update(double deltaTemps, ArrayList<PoissonEnnemi> poissons) {
        update(deltaTemps);
    }
}