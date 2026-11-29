package aventure.modele;

public class Arme extends Objet {

    private static final long serialVersionUID = 1L;

    private final int bonusDegats;

    public Arme(String nom, String description, int bonusDegats) {
        super(nom, description);
        this.bonusDegats = bonusDegats;
    }

    public int getBonusDegats() {
        return bonusDegats;
    }

    @Override
    public String utiliser(Joueur j) {
        Inventaire inventaire = j.getInventaire();
        if (inventaire.getArmeEquipee() == this) {
            return getNom() + " est déjà équipée.";
        }
        inventaire.equiper(this);
        return "Vous équipez " + getNom() + " : vos dégâts passent à "
                + j.getDegats() + " par attaque.";
    }
}
