package aventure;

import aventure.controleur.ControleurPrincipal;
import aventure.modele.Partie;
import aventure.vue.VueConsole;
import aventure.vue.VueGraphique;
import java.awt.GraphicsEnvironment;

public class Main {

    public static void main(String[] args) {
        Partie partie = new Partie("Aventurier");
        if (GraphicsEnvironment.isHeadless() || demandeLaConsole(args)) {
            new ControleurPrincipal(new VueConsole(), partie).lancer();
        } else {
            lancerInterfaceGraphique(partie);
        }
    }

    private static boolean demandeLaConsole(String[] args) {
        for (String argument : args) {
            if (argument.equalsIgnoreCase("--console")) {
                return true;
            }
        }
        return false;
    }

    /** La boucle de jeu tourne dans son propre thread : Swing garde le sien. */
    private static void lancerInterfaceGraphique(Partie partie) {
        VueGraphique vue = new VueGraphique();
        ControleurPrincipal controleur = new ControleurPrincipal(vue, partie);
        vue.afficher();
        Thread jeu = new Thread(() -> {
            controleur.lancer();
            vue.terminer();
        }, "boucle-de-jeu");
        jeu.start();
    }
}
