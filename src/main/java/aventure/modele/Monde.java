package aventure.modele;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Monde implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Salle> salles = new ArrayList<>();
    private Salle salleDepart;

    private Monde() {
    }

    public Salle getSalleDepart() {
        return salleDepart;
    }

    public List<Salle> getSalles() {
        return Collections.unmodifiableList(salles);
    }

    /** Construit le donjon du jeu : dix salles, quatre monstres, un trésor. */
    public static Monde creerDonjon() {
        Monde monde = new Monde();

        // Objets
        Cle cleRouillee = new Cle("cle", "Une vieille clé rouillée.");
        Cle cleArgent = new Cle("cle argent", "Une clé en argent finement ciselée.");
        Arme epee = new Arme("epee", "Une épée en fer, solide et bien équilibrée (+3 dégâts).", 3);
        Arme hache = new Arme("hache", "Une lourde hache de guerre, bien forgée (+4 dégâts).", 4);
        Potion potion = new Potion("potion", "Un flacon rouge qui sent la cerise (+10 PV).", 10);
        Potion potionTour = new Potion("potion", "Un flacon rouge qui sent la cerise (+10 PV).", 10);
        Potion grandePotion = new Potion("grande potion",
                "Un grand flacon doré qui scintille (+20 PV).", 20);

        // Salles
        Salle hall = new Salle("Hall d'entrée",
                "Un grand hall en pierre, éclairé par des torches. Quatre portes s'offrent à vous.");
        Salle armurerie = new Salle("Armurerie",
                "Des râteliers d'armes rouillées couvrent les murs.");
        Salle forge = new Salle("Forge",
                "Une forge encore tiède, où traînent enclumes et marteaux.");
        Salle cachot = new Salle("Cachot",
                "Une cellule humide qui sent la moisissure.");
        Salle jardin = new Salle("Jardin",
                "Un jardin étrangement paisible, envahi d'herbes médicinales.");
        Salle cave = new Salle("Cave",
                "Une cave sombre, tapissée de toiles d'araignée épaisses comme des draps.");
        Salle bibliotheque = new Salle("Bibliothèque",
                "Des étagères branlantes croulent sous les vieux livres.");
        Salle tour = new Salle("Tour",
                "Le sommet d'une tour de guet : de là-haut, on domine tout le donjon.");
        Salle trone = new Salle("Salle du trône",
                "Un trône de pierre fissuré domine la pièce.");
        Salle salleTresor = new Salle("Salle du trésor",
                "Une grande salle voûtée, étrangement lumineuse.");

        // Contenu des salles
        armurerie.ajouterObjet(epee);
        armurerie.ajouterObjet(potion);

        forge.ajouterObjet(hache);
        forge.ajouterPersonnage(new PNJ("forgeron",
                "Une lame solide fait toute la différence. Prenez la hache : elle frappe "
                + "plus fort que l'épée. Équipez-la depuis votre inventaire."));

        cachot.ajouterPersonnage(new Monstre("gobelin", 8, 2, cleRouillee));

        jardin.ajouterObjet(grandePotion);
        jardin.ajouterPersonnage(new PNJ("herboriste",
                "Une araignée géante rôde dans la cave, au sud du hall : elle garde une "
                + "clé d'argent. Et méfiez-vous de l'ogre, il garde le trésor."));

        cave.ajouterPersonnage(new Monstre("araignee", 12, 3, cleArgent));

        bibliotheque.ajouterPersonnage(new PNJ("sage",
                "Le gobelin du cachot garde une clé. Elle ouvre la porte du nord, "
                + "dans cette bibliothèque."));

        tour.ajouterObjet(potionTour);

        trone.ajouterPersonnage(new Monstre("squelette", 14, 3, null));

        salleTresor.ajouterPersonnage(new Monstre("ogre", 20, 4, null));
        salleTresor.setTresor(new Tresor(
                "Un coffre rempli d'or et de gemmes scintille devant vous !"));

        // Sorties libres
        relier(hall, Direction.NORD, bibliotheque, Direction.SUD);
        relier(hall, Direction.EST, armurerie, Direction.OUEST);
        relier(hall, Direction.OUEST, cachot, Direction.EST);
        relier(hall, Direction.SUD, cave, Direction.NORD);
        relier(armurerie, Direction.NORD, forge, Direction.SUD);
        relier(cachot, Direction.OUEST, jardin, Direction.EST);
        relier(bibliotheque, Direction.EST, tour, Direction.OUEST);

        // Portes verrouillées
        bibliotheque.ajouterSortie(Direction.NORD, new Sortie(trone, cleRouillee));
        trone.ajouterSortie(Direction.SUD, new Sortie(bibliotheque));
        trone.ajouterSortie(Direction.NORD, new Sortie(salleTresor, cleArgent));
        salleTresor.ajouterSortie(Direction.SUD, new Sortie(trone));

        monde.salles.add(hall);
        monde.salles.add(armurerie);
        monde.salles.add(forge);
        monde.salles.add(cachot);
        monde.salles.add(jardin);
        monde.salles.add(cave);
        monde.salles.add(bibliotheque);
        monde.salles.add(tour);
        monde.salles.add(trone);
        monde.salles.add(salleTresor);
        monde.salleDepart = hall;
        return monde;
    }

    /** Crée deux sorties libres, une dans chaque sens, entre deux salles. */
    private static void relier(Salle a, Direction deAversB, Salle b, Direction deBversA) {
        a.ajouterSortie(deAversB, new Sortie(b));
        b.ajouterSortie(deBversA, new Sortie(a));
    }
}
