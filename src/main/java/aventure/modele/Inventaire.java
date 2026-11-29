package aventure.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Inventaire implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Objet> objets = new ArrayList<>();
    private Arme armeEquipee;

    public void ajouter(Objet o) {
        objets.add(o);
    }

    /** Retire un objet. Si c'était l'arme équipée, elle est déséquipée. */
    public void retirer(Objet o) {
        objets.remove(o);
        if (o == armeEquipee) {
            armeEquipee = null;
        }
    }

    /** Cherche un objet par son nom, sans tenir compte de la casse. */
    public Objet trouver(String nom) {
        if (nom == null) {
            return null;
        }
        for (Objet o : objets) {
            if (o.getNom().equalsIgnoreCase(nom.trim())) {
                return o;
            }
        }
        return null;
    }

    /**
     * Équipe une arme de l'inventaire, à la place de la précédente.
     * Renvoie false si l'arme n'est pas portée par le joueur.
     */
    public boolean equiper(Arme arme) {
        if (!objets.contains(arme)) {
            return false;
        }
        armeEquipee = arme;
        return true;
    }

    /** Renvoie l'arme équipée, ou null s'il n'y en a pas. */
    public Arme getArmeEquipee() {
        return armeEquipee;
    }

    public List<Objet> getObjets() {
        return Collections.unmodifiableList(objets);
    }

    public boolean estVide() {
        return objets.isEmpty();
    }
}
