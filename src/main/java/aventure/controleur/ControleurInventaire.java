package aventure.controleur;

import aventure.modele.Partie;
import aventure.vue.Vue;

public class ControleurInventaire implements Controleur {

    private Partie partie;
    private final Vue vue;
    private final ControleurPrincipal principal;

    public ControleurInventaire(Partie partie, Vue vue, ControleurPrincipal principal) {
        this.partie = partie;
        this.vue = vue;
        this.principal = principal;
    }

    @Override
    public void setPartie(Partie partie) {
        this.partie = partie;
    }

    @Override
    public void traiter(Commande c) {
        switch (c.getVerbe()) {
            case "equiper" -> {
                if (manqueArgument(c, "equiper epee")) {
                    return;
                }
                partie.equiper(c.getArgument());
                partie.consulterInventaire();
            }
            case "utiliser" -> {
                if (manqueArgument(c, "utiliser potion")) {
                    return;
                }
                partie.utiliser(c.getArgument());
                partie.consulterInventaire();
            }
            case "fermer", "retour" -> {
                principal.fermerInventaire();
                vue.afficherMessage("Inventaire fermé.");
            }
            default -> vue.afficherMessage(
                    "Dans l'inventaire : equiper <arme>, utiliser <objet>, fermer.");
        }
    }

    private boolean manqueArgument(Commande c, String exemple) {
        if (c.getArgument().isEmpty()) {
            vue.afficherMessage("Précisez une cible, par exemple : " + exemple);
            return true;
        }
        return false;
    }
}
