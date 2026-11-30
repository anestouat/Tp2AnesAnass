package ca.qc.bdeb.sim.tp2anesanass;

import javafx.geometry.Point2D;
import javafx.geometry.VPos;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

import java.util.ArrayList;

public class Partie {
    public static final double LARGEUR_NIVEAU = 8 * MainJavaFX.LARGEUR;

    private static final double DUREE_TEXTE_NIVEAU = 4;
    private static final double DUREE_FIN_PARTIE = 3;
    private static final double LARGEUR_BARRE_VIE = 150;
    private static final double ESPACE_GRILLE_CHAMP = 50;

    private final Gontrand gontrand = new Gontrand();
    private final ArrayList<PoissonEnnemi> poissons = new ArrayList<>();
    private final ArrayList<Projectile> projectiles = new ArrayList<>();
    private final ArrayList<Decor> decors = new ArrayList<>();
    private Baril baril;
    private Camera camera;

    private int numeroNiveau;
    private Color couleurFond;
    private double tempsDansLeNiveau;
    private double tempsAvantProchainGroupe;

    private boolean perdue = false;
    private double tempsDepuisDefaite = 0;
    private boolean enPause = false;
    private boolean modeDebug = false;
    private boolean afficherChamp = false; // touche F

    public Partie() {
        commencerNiveau(1);
    }

    private void commencerNiveau(int numero) {
        numeroNiveau = numero;
        tempsDansLeNiveau = 0;
        tempsAvantProchainGroupe = intervalleEntreGroupes();

        couleurFond = Color.hsb(Hasard.entre(190, 270), 0.84, 1.0);
        camera = new Camera();
        baril = new Baril();
        poissons.clear();
        projectiles.clear();
        creerDecors();

        gontrand.recommencerAGauche();
    }

    private void creerDecors() {
        decors.clear();
        double x = 0;
        while (x < LARGEUR_NIVEAU) {
            decors.add(new Decor(x));
            x += Decor.LARGEUR + Hasard.entre(50, 100);
        }
    }

    private double intervalleEntreGroupes() {
        return 0.75 + 1 / Math.sqrt(numeroNiveau);
    }

    public boolean estTerminee() {
        return perdue && tempsDepuisDefaite >= DUREE_FIN_PARTIE;
    }

    public void update(double deltaTemps) {
        gererTouchesSpeciales();

        if (enPause) {
            return;
        }
        if (perdue) {
            tempsDepuisDefaite += deltaTemps;
            return;
        }

        tempsDansLeNiveau += deltaTemps;

        gontrand.update(deltaTemps);
        gontrand.garderDansLaZone(camera.getX(), LARGEUR_NIVEAU);
        if (gontrand.getDroite() >= LARGEUR_NIVEAU) {
            commencerNiveau(numeroNiveau + 1);
            return;
        }
        camera.suivre(gontrand);

        if (Input.isKeyPressed(KeyCode.SPACE) && gontrand.peutTirer()) {
            projectiles.addAll(gontrand.tirer());
        }

        faireApparaitrePoissons(deltaTemps);
        baril.update(deltaTemps);

        for (PoissonEnnemi poisson : poissons) {
            poisson.update(deltaTemps);
        }
        for (Projectile projectile : projectiles) {
            projectile.update(deltaTemps, poissons);
        }

        gererCollisions();

        poissons.removeIf(poisson -> camera.estHorsEcran(poisson));
        projectiles.removeIf(projectile -> camera.estHorsEcran(projectile));
    }

    private void gererTouchesSpeciales() {
        if (Input.vientDEtreAppuyee(KeyCode.P)) {
            enPause = !enPause;
        }
        if (Input.vientDEtreAppuyee(KeyCode.D)) {
            modeDebug = !modeDebug;
        }
        if (Input.vientDEtreAppuyee(KeyCode.F)) {
            afficherChamp = !afficherChamp;
        }

        if (Input.vientDEtreAppuyee(KeyCode.Q)) {
            gontrand.setTypeProjectile(TypeProjectile.ETOILE);
        }
        if (Input.vientDEtreAppuyee(KeyCode.W)) {
            gontrand.setTypeProjectile(TypeProjectile.HIPPOCAMPES);
        }
        if (Input.vientDEtreAppuyee(KeyCode.E)) {
            gontrand.setTypeProjectile(TypeProjectile.SARDINES);
        }

        if (Input.vientDEtreAppuyee(KeyCode.R) && !perdue) {
            gontrand.remettreToutesLesVies();
        }
        if (Input.vientDEtreAppuyee(KeyCode.T) && !perdue) {
            commencerNiveau(numeroNiveau + 1);
        }
    }

    private void faireApparaitrePoissons(double deltaTemps) {
        tempsAvantProchainGroupe -= deltaTemps;

        if (tempsAvantProchainGroupe <= 0) {
            int nombre = Hasard.entierEntre(1, 5);
            double xDroiteEcran = camera.getX() + MainJavaFX.LARGEUR;

            for (int i = 0; i < nombre; i++) {
                poissons.add(new PoissonEnnemi(xDroiteEcran, numeroNiveau));
            }
            tempsAvantProchainGroupe = intervalleEntreGroupes();
        }
    }

    private void gererCollisions() {
        poissons.removeIf(poisson -> estToucheParUnProjectile(poisson));

        for (PoissonEnnemi poisson : poissons) {
            if (!gontrand.estInvincible() && gontrand.enCollisionAvec(poisson)) {
                gontrand.perdreVie();
                if (gontrand.getVies() <= 0) {
                    perdue = true;
                }
                if (!baril.estOuvert() && gontrand.enCollisionAvec(baril)) {
                    baril.ouvrir();
                    gontrand.setTypeProjectile(TypeProjectile.auHasardSauf(gontrand.getTypeProjectile()));
                }
            }
        }
    }

    private boolean estToucheParUnProjectile(PoissonEnnemi poisson) {
        for (Projectile projectile : projectiles) {
            if (projectile.enCollisionAvec(poisson)) {
                return true;
            }
        }
        return false;
    }

    private ArrayList<ObjetDuJeu> objetsAvecCollisions() {
        ArrayList<ObjetDuJeu> objets = new ArrayList<>();
        objets.add(baril);
        objets.addAll(poissons);
        objets.addAll(projectiles);
        objets.add(gontrand);
        return objets;
    }

    public void draw(GraphicsContext context) {
        context.setFill(couleurFond);
        context.fillRect(0, 0, MainJavaFX.LARGEUR, MainJavaFX.HAUTEUR);

        for (Decor decor : decors) {
            decor.draw(context, camera);
        }
        for (ObjetDuJeu objet : objetsAvecCollisions()) {
            objet.draw(context, camera);
        }
        if (afficherChamp) {
            dessinerChampElectrique(context);
        }

        if (modeDebug) {
            dessinerDebug(context);
        }

        dessinerBarreDeVie(context);
        if (tempsDansLeNiveau < DUREE_TEXTE_NIVEAU) {
            dessinerTexteAuCentre(context, "NIVEAU " + numeroNiveau, Color.WHITE);
        }
        if (perdue) {
            dessinerTexteAuCentre(context, "FIN DE PARTIE", Color.DARKRED);
        }
        if (enPause) {
            context.setFill(Color.rgb(0, 0, 0, 0.5));
            context.fillRect(0, 0, MainJavaFX.LARGEUR, MainJavaFX.HAUTEUR);
            dessinerTexteAuCentre(context, "PAUSE", Color.WHITE);
        }
    }

    private void dessinerBarreDeVie(GraphicsContext context) {
        double x = 10, y = 10, hauteur = 20;
        double largeurRemplie = LARGEUR_BARRE_VIE * gontrand.getVies() / Gontrand.VIES_MAX;

        context.setFill(Color.WHITE);
        context.fillRect(x, y, largeurRemplie, hauteur);
        context.setStroke(Color.WHITE);
        context.setLineWidth(2);
        context.strokeRect(x, y, LARGEUR_BARRE_VIE, hauteur);

        Image icone = gontrand.getTypeProjectile().getIcone();
        double hauteurIcone = 26;
        double largeurIcone = icone.getWidth() / icone.getHeight() * hauteurIcone;
        context.drawImage(icone, x + LARGEUR_BARRE_VIE + 10, y - 3, largeurIcone, hauteurIcone);
    }

    private void dessinerTexteAuCentre(GraphicsContext context, String texte, Color couleur) {
        context.setFill(couleur);
        context.setFont(Font.font(50));
        context.setTextAlign(TextAlignment.CENTER);
        context.setTextBaseline(VPos.CENTER);
        context.fillText(texte, MainJavaFX.LARGEUR / 2, MainJavaFX.HAUTEUR / 2);
    }

    private void dessinerDebug(GraphicsContext context) {
        for (ObjetDuJeu objet : objetsAvecCollisions()) {
            objet.drawDebug(context, camera);
        }

        double xLigne = MainJavaFX.LARGEUR / 5;
        context.setStroke(Color.YELLOW);
        context.strokeLine(xLigne, 0, xLigne, MainJavaFX.HAUTEUR);

        double pourcentage = gontrand.getGauche() / LARGEUR_NIVEAU * 100;
        context.setFill(Color.WHITE);
        context.setFont(Font.font(13));
        context.setTextAlign(TextAlignment.LEFT);
        context.setTextBaseline(VPos.TOP);
        context.fillText("Poissons : " + poissons.size(), 10, 40);
        context.fillText("Projectiles : " + projectiles.size(), 10, 56);
        context.fillText(String.format("Position : %.1f %%", pourcentage), 10, 72);
    }

    private void dessinerChampElectrique(GraphicsContext context) {
        for (double x = 0; x < LARGEUR_NIVEAU; x += ESPACE_GRILLE_CHAMP) {
            for (double y = 0; y < MainJavaFX.HAUTEUR; y += ESPACE_GRILLE_CHAMP) {
                Point2D positionMonde = new Point2D(x, y);

                if (camera.estVisible(positionMonde)) {
                    Point2D champ = BoiteSardines.champElectrique(poissons, positionMonde);
                    UtilitairesDessins.dessinerVecteurForce(
                            camera.coordoEcran(positionMonde), champ, context);
                }
            }
        }

        for (Projectile projectile : projectiles) {
            if (projectile instanceof BoiteSardines) {
                UtilitairesDessins.dessinerVecteurForce(
                        camera.coordoEcran(projectile.getCentre()),
                        projectile.getAcceleration(),
                        context);
            }
        }
    }
}