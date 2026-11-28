package ca.qc.bdeb.sim.tp2anesanass;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Background;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;


public class MainJavaFX extends Application {
    public static final double LARGEUR = 900, HAUTEUR = 520;

    private static final Color BLEU = Color.web("#2A7FFF");
    private static final String MEMBRE_1 = "Anes Touat";
    private static final String MEMBRE_2 = "Anass Faqir";

    private Stage stage;
    private AnimationTimer timer;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Gontrand le Flétan");
        stage.getIcons().add(new Image("gontrand.png"));
        stage.setResizable(false);

        stage.setScene(creerSceneAccueil());
        stage.show();
    }



    private Scene creerSceneAccueil() {
        ImageView logo = new ImageView(new Image("logo.png"));
        logo.setFitHeight(440);
        logo.setPreserveRatio(true);

        Button boutonJouer = new Button("Jouer!");
        Button boutonInfos = new Button("Infos");
        boutonJouer.setOnAction(e -> stage.setScene(creerSceneJeu()));
        boutonInfos.setOnAction(e -> stage.setScene(creerSceneInfos()));

        HBox boutons = new HBox(10, boutonJouer, boutonInfos);
        boutons.setAlignment(Pos.CENTER);

        VBox racine = new VBox(10, logo, boutons);
        racine.setAlignment(Pos.CENTER);
        racine.setBackground(Background.fill(BLEU));

        Scene scene = new Scene(racine, LARGEUR, HAUTEUR);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                Platform.exit(); // ferme le programme
            }
        });
        return scene;
    }


    private Scene creerSceneInfos() {
        Text titre = new Text("Gontrand le Flétan");
        titre.setFont(Font.font(50));

        ImageView poisson = new ImageView(PoissonEnnemi.imageAuHasard());
        poisson.setFitHeight(110);
        poisson.setPreserveRatio(true);

        Text par = new Text("Par " + MEMBRE_1 + " et " + MEMBRE_2);
        par.setFont(Font.font(22));

        Text explication = new Text(
                "Travail remis à Raouf Babari. Graphismes adaptés de https://game-icons.net/ "
                        + "et de https://openclipart.org/. Développé dans le cadre du cours 420-SF3-RE - "
                        + "Développement d'applications dans un environnement graphique, "
                        + "au Collège de Bois-de-Boulogne.");
        explication.setWrappingWidth(780);
        explication.setTextAlignment(TextAlignment.CENTER);

        Button boutonRetour = new Button("Retour");
        boutonRetour.setOnAction(e -> stage.setScene(creerSceneAccueil()));

        VBox racine = new VBox(15, titre, poisson, par, explication, boutonRetour);
        racine.setAlignment(Pos.CENTER);
        racine.setBackground(Background.fill(BLEU));

        Scene scene = new Scene(racine, LARGEUR, HAUTEUR);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                stage.setScene(creerSceneAccueil());
            }
        });
        return scene;
    }


    private Scene creerSceneJeu() {
        Canvas canvas = new Canvas(LARGEUR, HAUTEUR);
        GraphicsContext context = canvas.getGraphicsContext2D();
        Pane racine = new Pane(canvas);
        Scene scene = new Scene(racine, LARGEUR, HAUTEUR);


        Partie partie = new Partie();
        Input.vider();

        timer = new AnimationTimer() {
            private long dernierTemps = 0;

            @Override
            public void handle(long maintenant) {

                if (dernierTemps == 0) {
                    dernierTemps = maintenant;
                    return;
                }
                double deltaTemps = (maintenant - dernierTemps) * 1e-9;
                dernierTemps = maintenant;

                partie.update(deltaTemps);
                partie.draw(context);

                if (partie.estTerminee()) {
                    retournerAccueil();
                }
            }
        };
        timer.start();


        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                retournerAccueil();
            } else {
                Input.setKeyPressed(e.getCode(), true);
            }
        });
        scene.setOnKeyReleased(e -> Input.setKeyPressed(e.getCode(), false));

        return scene;
    }

    private void retournerAccueil() {
        timer.stop();
        Input.vider();
        stage.setScene(creerSceneAccueil());
    }
}