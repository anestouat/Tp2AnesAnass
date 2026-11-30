package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import java.util.ArrayList;

public class Gontrand extends ObjetDuJeu {
    public static final int VIES_MAX = 4;
    private static final double LARGEUR = 102, HAUTEUR = 90;
    private static final double ACCELERATION = 1000;      // px/s²
    private static final double VITESSE_MAX = 300;        // px/s
    private static final double DUREE_INVINCIBLE = 2;     // secondes
    private static final double DUREE_CLIGNOTEMENT = 0.25;
    private static final double DELAI_ENTRE_TIRS = 0.5;
    private static final Image IMAGE_NORMALE = new Image("gontrand.png");
    private static final Image IMAGE_AVANCE = new Image("gontrand-avant.png");
    private static final Image IMAGE_OUTCH = new Image("gontrand-outch.png");

    private int vies = VIES_MAX;
    private double tempsDepuisDernierCoup = DUREE_INVINCIBLE; // pas invincible au début
    private double tempsDepuisDernierTir = DELAI_ENTRE_TIRS;// peut tirer tout de suite
    private TypeProjectile typeProjectile = TypeProjectile.ETOILE;
    // le personnage du joueur, bouge avec les flèches et tire des projectiles
    public Gontrand() {
        super(Point2D.ZERO, new Point2D(LARGEUR, HAUTEUR), IMAGE_NORMALE);
        recommencerAGauche();
    }

    @Override
    public void update(double deltaTemps) {
// accélération selon les flèches, sur chaque axe
        double ax = accelerationSurUnAxe(
                Input.isKeyPressed(KeyCode.LEFT), Input.isKeyPressed(KeyCode.RIGHT),
                velocite.getX(), deltaTemps);
        double ay = accelerationSurUnAxe(
                Input.isKeyPressed(KeyCode.UP), Input.isKeyPressed(KeyCode.DOWN),
                velocite.getY(), deltaTemps);
        acceleration = new Point2D(ax, ay);


        // met à jour la vitesse et la position
        updatePhysique(deltaTemps);

// limite la vitesse dans chaque direction
        velocite = new Point2D(
                Math.clamp(velocite.getX(), -VITESSE_MAX, VITESSE_MAX),
                Math.clamp(velocite.getY(), -VITESSE_MAX, VITESSE_MAX));
// les chronos avancent
        tempsDepuisDernierCoup += deltaTemps;
        tempsDepuisDernierTir += deltaTemps;
        choisirImage();
    }

    // accélère si une touche est enfoncée, sinon freine
    private double accelerationSurUnAxe(boolean versMoins, boolean versPlus,
                                        double vitesse, double deltaTemps) {
        if (versMoins) {
            return -ACCELERATION;
        }
        if (versPlus) {
            return ACCELERATION;
        }


        // aucune touche, on freine sans dépasser l'arrêt
        double freinage = Math.min(ACCELERATION, Math.abs(vitesse) / deltaTemps);
        return -Math.signum(vitesse) * freinage;
    }

    // image selon l'état, outch, avance ou normale
    private void choisirImage() {
        if (estInvincible()) {
            image = IMAGE_OUTCH;
        } else if (velocite.magnitude() > 1) { // il bouge (on ignore les vitesses minuscules)
            image = IMAGE_AVANCE;
        } else {
            image = IMAGE_NORMALE;
        }
    }

    @Override
    public void draw(GraphicsContext context, Camera camera) {
// invincible, il disparaît un intervalle sur deux pour clignoter
        int numeroIntervalle = (int) (tempsDepuisDernierCoup / DUREE_CLIGNOTEMENT);
        boolean cache = estInvincible() && numeroIntervalle % 2 == 1;

        if (!cache) {
            super.draw(context, camera);
        }
    }

    // l'empêche de sortir de la zone
    public void garderDansLaZone(double xMin, double xMax) {
        double x = Math.clamp(position.getX(), xMin, xMax - taille.getX());
        double y = Math.clamp(position.getY(), 0, MainJavaFX.HAUTEUR - taille.getY());

        // S'il frappe un bord, sa vitesse dans cette direction tombe à 0
        double vx = (x == position.getX()) ? velocite.getX() : 0;
        double vy = (y == position.getY()) ? velocite.getY() : 0;

        position = new Point2D(x, y);
        velocite = new Point2D(vx, vy);
    }


    // le remet à gauche au milieu, immobile
    public void recommencerAGauche() {
        position = new Point2D(0, (MainJavaFX.HAUTEUR - HAUTEUR) / 2);
        velocite = Point2D.ZERO;
        acceleration = Point2D.ZERO;
    }

    // enlève une vie et part l'invincibilité
    public void perdreVie() {
        vies--;
        tempsDepuisDernierCoup = 0;
    }

    // vrai tant que l'invincibilité n'est pas finie
    public boolean estInvincible() {
        return tempsDepuisDernierCoup < DUREE_INVINCIBLE;
    }

    public void remettreToutesLesVies() {
        vies = VIES_MAX;
    }

    public int getVies() {
        return vies;
    }


    // vrai si le délai entre deux tirs est écoulé
    public boolean peutTirer() {
        return tempsDepuisDernierTir >= DELAI_ENTRE_TIRS;
    }
    // remet le chrono à zéro et crée les projectiles du type choisi
    public ArrayList<Projectile> tirer() {
        tempsDepuisDernierTir = 0;
        return typeProjectile.creer(getCentre());
    }

    public TypeProjectile getTypeProjectile() {
        return typeProjectile;
    }

    public void setTypeProjectile(TypeProjectile typeProjectile) {
        this.typeProjectile = typeProjectile;
    }
}