package aventure.modele;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InventaireTest {

    @Test
    void plusieursArmesPeuventEtrePorteesMaisUneSeuleEstEquipee() {
        Inventaire inventaire = new Inventaire();
        Arme epee = new Arme("epee", "d", 3);
        Arme hache = new Arme("hache", "d", 4);
        inventaire.ajouter(epee);
        inventaire.ajouter(hache);

        assertEquals(2, inventaire.getObjets().size());
        assertNull(inventaire.getArmeEquipee());

        assertTrue(inventaire.equiper(epee));
        assertSame(epee, inventaire.getArmeEquipee());

        assertTrue(inventaire.equiper(hache));
        assertSame(hache, inventaire.getArmeEquipee());
    }

    @Test
    void onNePeutPasEquiperUneArmeQueLOnNePortePas() {
        Inventaire inventaire = new Inventaire();

        assertFalse(inventaire.equiper(new Arme("epee", "d", 3)));
        assertNull(inventaire.getArmeEquipee());
    }

    @Test
    void retirerLArmeEquipeeLaDesequipe() {
        Inventaire inventaire = new Inventaire();
        Arme epee = new Arme("epee", "d", 3);
        inventaire.ajouter(epee);
        inventaire.equiper(epee);
        inventaire.retirer(epee);

        assertNull(inventaire.getArmeEquipee());
        assertTrue(inventaire.estVide());
    }

    @Test
    void plusieursPotionsSontAutorisees() {
        Inventaire inventaire = new Inventaire();
        inventaire.ajouter(new Potion("potion", "d", 10));
        inventaire.ajouter(new Potion("potion", "d", 10));

        assertEquals(2, inventaire.getObjets().size());
    }

    @Test
    void trouverIgnoreLaCasseEtLesEspaces() {
        Inventaire inventaire = new Inventaire();
        inventaire.ajouter(new Arme("epee", "d", 3));

        assertNotNull(inventaire.trouver("  EPEE "));
        assertNull(inventaire.trouver("hache"));
    }

    @Test
    void uneSortieNeSeDeverrouillePasAvecUneMauvaiseCle() {
        Cle bonne = new Cle("cle", "d");
        Cle mauvaise = new Cle("cle", "d");
        Sortie sortie = new Sortie(new Salle("s", "d"), bonne);

        assertTrue(sortie.estVerrouillee());
        assertFalse(sortie.deverrouiller(mauvaise));
        assertTrue(sortie.estVerrouillee());
        assertTrue(sortie.deverrouiller(bonne));
        assertFalse(sortie.estVerrouillee());
    }
}
