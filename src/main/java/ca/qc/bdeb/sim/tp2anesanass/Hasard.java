package ca.qc.bdeb.sim.tp2anesanass;

import java.util.Random;

public class Hasard {
    private static final Random random = new Random();
    // petites méthodes pour générer du hasard
    private Hasard() {}// un seul générateur pour tout le jeu

    // nombre décimal entre min et max
    public static double entre(double min, double max) {
        return min + random.nextDouble() * (max - min);
    }

    // entier entre min et max, les deux inclus
    public static int entierEntre(int min, int max) {
        return random.nextInt(min, max + 1);
    }
    // donne 1 ou -1 au hasard
    public static int signe() {
        return random.nextBoolean() ? 1 : -1;
    }
}

