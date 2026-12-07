package aventure.controleur;

import aventure.modele.EtatPartie;
import aventure.modele.Partie;
import aventure.persistance.GestionnaireSauvegarde;
import aventure.vue.Vue;

public class ControleurPrincipal {

    private final Vue vue;
    private Partie partie;
    private final ControleurExploration exploration;
    private final ControleurCombat combat;
    private final ControleurInventaire inventaire;
    private boolean inventaireOuvert = false;
    private Controleur controleurCourant;

    public ControleurPrincipal(Vue vue, Partie partie) {
        this.vue = vue;
        this.partie = partie;
        this.partie.ajouterObservateur(vue);
        vue.setPartie(partie);
        this.exploration = new ControleurExploration(partie, vue, new GestionnaireSauvegarde(), this);
        this.combat = new ControleurCombat(partie, vue);
        this.inventaire = new ControleurInventaire(partie, vue, this);
        this.controleurCourant = exploration;
    }

    /** Boucle principale : lire une saisie, la faire traiter, recommencer. */
    public void lancer() {
        vue.afficherMessage("=== Le Donjon oublié ===\nTapez « aide » pour voir les commandes.");
        partie.observer();

        while (partie.getEtat() == EtatPartie.EN_COURS) {
            String saisie = vue.lireSaisie();
            if (saisie == null) {
                return;
            }
            Commande commande = Commande.analyser(saisie);
            if (commande.getVerbe().isEmpty()) {
                continue;
            }
            if (commande.getVerbe().equals("quitter")) {
                vue.afficherMessage("À bientôt, aventurier !");
                return;
            }
            controleurCourant.traiter(commande);
            choisirControleur();
        }
        vue.afficherMessage("Fin de la partie.");
    }

    /** Ouvre le menu d'inventaire (appelée par le contrôleur d'exploration). */
    public void ouvrirInventaire() {
        inventaireOuvert = true;
        partie.consulterInventaire();
        vue.afficherMessage("Inventaire ouvert : equiper <arme>, utiliser <objet>, fermer.");
    }

    /** Ferme le menu d'inventaire (appelée par le contrôleur d'inventaire). */
    public void fermerInventaire() {
        inventaireOuvert = false;
    }

    /** Remplace la partie courante (après un chargement) et reconnecte la vue. */
    public void remplacerPartie(Partie nouvelle) {
        this.partie = nouvelle;
        nouvelle.ajouterObservateur(vue);
        vue.setPartie(nouvelle);
        exploration.setPartie(nouvelle);
        combat.setPartie(nouvelle);
        inventaire.setPartie(nouvelle);
        inventaireOuvert = false;
        choisirControleur();
    }

    /** Choisit le contrôleur selon le mode : combat, inventaire ou exploration. */
    private void choisirControleur() {
        if (partie.getCombatEnCours() != null) {
            controleurCourant = combat;
        } else if (inventaireOuvert) {
            controleurCourant = inventaire;
        } else {
            controleurCourant = exploration;
        }
    }
}
