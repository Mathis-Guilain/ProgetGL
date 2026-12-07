package aventure.vue;

import aventure.modele.ObservateurPartie;
import aventure.modele.Partie;

public interface Vue extends ObservateurPartie {

    
    String lireSaisie();

    void afficherMessage(String message);

    
    default void setPartie(Partie partie) {
    }
}
