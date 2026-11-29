# 🏰 Le Donjon oublié

> Jeu d'aventures médiéval-fantastique en ligne de commande, écrit en **Java 17** selon une architecture **Modèle-Vue-Contrôleur**.
> Projet de Génie Logiciel, Polytech Grenoble (INFO3), 2026-2027.

Vous incarnez un aventurier qui explore un donjon de dix salles : ramassez des armes et des potions, trouvez les clés qui ouvrent les portes verrouillées, affrontez quatre monstres au tour par tour et rapportez le trésor.

---

## Sommaire

- [Aperçu](#aperçu)
- [Fonctionnalités](#fonctionnalités)
- [Démarrage rapide](#démarrage-rapide)
- [Commandes](#commandes)
- [Le donjon](#le-donjon)
- [Architecture](#architecture)
- [Tests](#tests)
- [Structure du projet](#structure-du-projet)
- [Auteurs](#auteurs)

---

## Aperçu

```text
=== Le Donjon oublié ===
Tapez « aide » pour voir les commandes.

== Hall d'entrée ==
Un grand hall en pierre, éclairé par des torches. Quatre portes s'offrent à vous.
Sorties : nord, sud, est, ouest

> aller est
== Armurerie ==
Des râteliers d'armes rouillées couvrent les murs.
Objets ici : epee, potion
Sorties : nord, ouest

> prendre epee
Vous ramassez : epee. Ouvrez l'inventaire pour l'équiper.

> inventaire
Points de vie : 20/20 - dégâts par attaque : 2
Arme équipée : aucune
Inventaire :
 - epee : Une épée en fer, solide et bien équilibrée (+3 dégâts).

Inventaire ouvert : equiper <arme>, utiliser <objet>, fermer.

> equiper epee
Vous équipez epee : vos dégâts passent à 5 par attaque.
```

---

## Fonctionnalités

- **Exploration** : dix salles reliées par des sorties (nord, sud, est, ouest), dont deux portes verrouillées.
- **Objets** : armes, potions de soin, clés. Les clés sont consommées à l'ouverture d'une porte.
- **Inventaire illimité** : on peut porter plusieurs armes, mais une seule est **équipée** à la fois, depuis un menu dédié.
- **Combat au tour par tour** : attaquer, utiliser un objet ou tenter de fuir (la fuite peut échouer, et le monstre récupère alors toute sa santé).
- **Personnages** : quatre monstres, dont un gardien final, et trois personnages qui donnent des indices.
- **Sauvegarde et chargement** dans un fichier, hors combat uniquement.
- **Interface remplaçable** : le modèle ne connaît pas la vue, une interface graphique peut s'ajouter sans le modifier.

---

## Démarrage rapide

### Prérequis

| Outil | Version | Vérification |
|---|---|---|
| JDK | 17 ou supérieur | `java -version` |
| Apache Maven | 3.8 ou supérieur | `mvn -version` |

Un accès à Internet est nécessaire lors de la première compilation, pour que Maven télécharge ses plugins et JUnit. Aucune base de données ni configuration n'est requise.

### Compiler

Depuis le dossier qui contient le `pom.xml` :

```bash
mvn clean package
```

Cette commande compile le code, exécute les tests et produit `target/aventure-1.0.jar`. Pour ignorer les tests :

```bash
mvn clean package -DskipTests
```

### Lancer

```bash
java -jar target/aventure-1.0.jar
```

>  Le jeu se joue dans un terminal. Sous Windows, si les accents s'affichent mal, lancez d'abord `chcp 65001`.

### Sauvegarde

La commande `sauvegarder` écrit le fichier `sauvegarde.dat` dans le dossier depuis lequel le jeu a été lancé. La commande `charger` le relit.

---

## Commandes

Les noms d'objets et de personnages se tapent **sans accent** : `prendre epee`, `utiliser grande potion`, `parler sage`, `utiliser cle argent`.

### En exploration

| Commande | Effet |
|---|---|
| `aller <direction>` | Se déplace (`nord`, `sud`, `est`, `ouest`) |
| `observer` | Décrit la salle : objets, personnages, sorties |
| `prendre <objet>` | Ramasse un objet (synonyme : `ramasser`) |
| `utiliser <objet>` | Utilise un objet : clé, potion, arme |
| `parler <personnage>` | Parle à un personnage de la salle |
| `inventaire` | Ouvre le menu d'inventaire |
| `sauvegarder` | Enregistre la partie |
| `charger` | Recharge la partie sauvegardée |
| `aide` | Rappelle les commandes |
| `quitter` | Quitte le jeu |

### Dans le menu d'inventaire

| Commande | Effet |
|---|---|
| `equiper <arme>` | Équipe une arme à la place de l'arme actuelle |
| `utiliser <objet>` | Utilise un objet (potion, clé) |
| `fermer` | Retourne à l'exploration |

### En combat

| Commande | Effet |
|---|---|
| `attaquer` | Attaque le monstre, qui riposte s'il survit |
| `utiliser <objet>` | Utilise un objet, ce qui **coûte un tour** |
| `fuir` | Tente de fuir : 1 chance sur 2, sinon le monstre attaque |

En combat, le déplacement, le ramassage et la sauvegarde sont impossibles : seule une fuite réussie permet de quitter la salle.

---

## Le donjon

```mermaid
flowchart TD
    Hall["Hall d'entrée (départ)"]
    Arm["Armurerie"]
    Forge["Forge"]
    Cachot["Cachot"]
    Jardin["Jardin"]
    Cave["Cave"]
    Biblio["Bibliothèque"]
    Tour["Tour"]
    Trone["Salle du trône"]
    Tresor["Salle du trésor"]

    Hall ---|nord| Biblio
    Hall ---|est| Arm
    Hall ---|ouest| Cachot
    Hall ---|sud| Cave
    Arm ---|nord| Forge
    Cachot ---|ouest| Jardin
    Biblio ---|est| Tour
    Biblio -.->|"nord (clé rouillée)"| Trone
    Trone -.->|"nord (clé d'argent)"| Tresor
```

*Plan schématique : les traits pleins sont des passages libres, les pointillés des portes verrouillées.*

### Salles

| Salle | Contenu |
|---|---|
| Hall d'entrée | Point de départ |
| Armurerie | `epee` (+3 dégâts), `potion` (+10 PV) |
| Forge | `hache` (+4 dégâts), le forgeron |
| Cachot | Un gobelin |
| Jardin | `grande potion` (+20 PV), l'herboriste |
| Cave | Une araignée géante |
| Bibliothèque | Le sage |
| Tour | `potion` (+10 PV) |
| Salle du trône | Un squelette |
| Salle du trésor | Un ogre, le trésor |

### Bestiaire

| Monstre | Points de vie | Dégâts | Butin |
|---|---|---|---|
| Gobelin | 8 | 2 | clé rouillée |
| Araignée géante | 12 | 3 | clé d'argent |
| Squelette | 14 | 3 | aucun |
| Ogre | 20 | 4 | aucun |

Le joueur démarre avec **20 points de vie** et **2 dégâts** par attaque, avant bonus de l'arme équipée. Les points de vie ne se régénèrent pas d'eux-mêmes : les potions sont une ressource à gérer.

<details>
<summary> Solution (spoiler)</summary>

1. Prenez l'épée et la potion à l'armurerie, puis la hache à la forge, et équipez la hache.
2. Battez le gobelin au cachot et prenez la clé rouillée. Le jardin, plus loin, offre une grande potion.
3. Battez l'araignée dans la cave et prenez la clé d'argent.
4. Utilisez la clé rouillée dans la bibliothèque pour ouvrir la porte du nord.
5. Battez le squelette dans la salle du trône. Soignez-vous avant d'aller plus loin.
6. Utilisez la clé d'argent pour ouvrir la porte du nord, puis battez l'ogre : le trésor est à vous.

</details>

---

## Architecture

Le projet suit strictement le patron **Modèle-Vue-Contrôleur** :

```mermaid
flowchart LR
    Joueur(("Joueur")) -->|saisie| Vue
    Vue -->|saisie brute| CP["ControleurPrincipal"]
    CP --> CE["ControleurExploration"]
    CP --> CC["ControleurCombat"]
    CP --> CI["ControleurInventaire"]
    CE --> Partie
    CC --> Partie
    CI --> Partie
    Partie -.->|notification| Vue
    Vue -->|affichage| Joueur
```

| Paquetage | Rôle |
|---|---|
| `aventure.modele` | Règles du jeu et données : `Partie` (façade), `Monde`, `Salle`, `Sortie`, `Joueur`, `Monstre`, `PNJ`, `Inventaire`, `Objet` et ses sous-classes, `Combat` |
| `aventure.vue` | Interface `Vue` et sa réalisation `VueConsole` |
| `aventure.controleur` | Un contrôleur par mode de jeu (exploration, combat, inventaire), plus le `ControleurPrincipal` qui lit les saisies et choisit le bon contrôleur |
| `aventure.persistance` | `GestionnaireSauvegarde` : sérialisation Java de la partie |

**Principes de conception**

- **Le modèle ignore la vue** : `Partie` notifie ses observateurs (`ObservateurPartie`) avec un texte à afficher, patron *Observateur*.
- **Les contrôleurs sont sans règles de jeu** : ils traduisent une commande en appel à `Partie`, qui valide elle-même chaque action.
- **Un contrôleur par mode** : c'est le patron *État* appliqué aux contrôleurs, sans condition en cascade.
- **Polymorphisme des objets** : `Objet.utiliser(joueur)` est redéfini par `Cle`, `Potion` et `Arme`.

### Diagrammes UML

Les sources PlantUML (`.puml`) et les images sont dans [`docs/`](docs/).

| Diagramme | Fichier |
|---|---|
| Cas d'utilisation | [`cas-utilisation`](docs/cas-utilisation.png) |
| Séquences système | [`dss-combat`](docs/dss-combat.png), [`dss-utiliser-objet`](docs/dss-utiliser-objet.png) |
| Classes d'analyse | [`classes-analyse`](docs/classes-analyse.png) |
| Classes du modèle | [`classes-modele-partie`](docs/classes-modele-partie.png), [`classes-modele-personnages-objets`](docs/classes-modele-personnages-objets.png) |
| Vue, contrôleurs, persistance | [`classes-vue-controleur`](docs/classes-vue-controleur.png) |
| Séquence MVC « attaquer » | [`sequence-attaquer`](docs/sequence-attaquer.png) |
| États de la partie | [`etats-partie`](docs/etats-partie.png) |

![Vue, contrôleurs et persistance](docs/classes-vue-controleur.png)

---

## Tests

Les tests unitaires (JUnit 5) portent sur le modèle : combat, inventaire, sorties verrouillées, parcours complet jusqu'au trésor, sérialisation. Ils sont lancés par `mvn clean package`, ou seuls avec :

```bash
mvn test
```

---

## Structure du projet

```text
aventure/
├── pom.xml
├── readme.txt
├── README.md
├── docs/                      diagrammes UML (.puml et .png)
└── src/
    ├── main/java/aventure/
    │   ├── Main.java
    │   ├── modele/
    │   ├── vue/
    │   ├── controleur/
    │   └── persistance/
    └── test/java/aventure/modele/
```

---

## Auteurs

- Guilain Mathis
- Albalat Nathan

Polytech Grenoble, INFO5, Génie Logiciel, 2026-2027.
