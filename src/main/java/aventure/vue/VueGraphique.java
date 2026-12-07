package aventure.vue;

import aventure.modele.Arme;
import aventure.modele.Combat;
import aventure.modele.EtatPartie;
import aventure.modele.Inventaire;
import aventure.modele.Joueur;
import aventure.modele.Monstre;
import aventure.modele.Objet;
import aventure.modele.Partie;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.lang.reflect.InvocationTargetException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.ToolTipManager;
import javax.swing.UIManager;

/**
 * Vue graphique Swing. Les boutons et le champ de saisie produisent les mêmes
 * commandes textuelles que la console : les contrôleurs ne voient aucune
 * différence. La boucle de jeu tourne dans un thread à part et attend les
 * commandes dans une file (lireSaisie) ; les mises à jour de l'écran sont
 * renvoyées vers le thread graphique de Swing.
 */
public class VueGraphique implements Vue {

    /** Instantané de l'état du jeu, lu sur le thread de jeu puis affiché par Swing. */
    private record Instantane(int pv, int pvMax, int degats, String arme,
            List<String> noms, List<String> libelles, List<String> descriptions,
            String combat, boolean enCombat, boolean termine) {
    }

    private final BlockingQueue<String> commandes = new LinkedBlockingQueue<>();
    private volatile Partie partie;

    // Composants (accédés uniquement depuis le thread graphique)
    private JFrame fenetre;
    private JTextArea journal;
    private JProgressBar barreVie;
    private JLabel libelleDegats;
    private JLabel libelleArme;
    private JLabel libelleCombat;
    private DefaultListModel<String> modeleInventaire;
    private JList<String> listeInventaire;
    private JButton boutonUtiliser;
    private JTextField champCommande;
    private JButton boutonEnvoyer;
    private final List<JButton> boutonsExploration = new ArrayList<>();
    private final List<JButton> boutonsCombat = new ArrayList<>();
    private final List<String> nomsObjets = new ArrayList<>();
    private final List<String> descriptionsObjets = new ArrayList<>();
    private boolean partieTerminee;

    public VueGraphique() {
        try {
            SwingUtilities.invokeAndWait(this::construire);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        } catch (InvocationTargetException e) {
            throw new IllegalStateException(e.getCause());
        }
    }

    // ------------------------------------------------------------------
    // Interface Vue
    // ------------------------------------------------------------------

    /** Attend une commande saisie ou cliquée par le joueur. */
    @Override
    public String lireSaisie() {
        try {
            return commandes.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        }
    }

    @Override
    public void afficherMessage(String message) {
        SwingUtilities.invokeLater(() -> {
            journal.append(message + "\n\n");
            journal.setCaretPosition(journal.getDocument().getLength());
        });
    }

    /** Appelée par la Partie : affiche le texte et rafraîchit les panneaux. */
    @Override
    public void partieModifiee(String evenement) {
        afficherMessage(evenement);
        rafraichir();
    }

    @Override
    public void setPartie(Partie partie) {
        this.partie = partie;
        rafraichir();
    }

    // ------------------------------------------------------------------
    // Cycle de vie de la fenêtre
    // ------------------------------------------------------------------

    public void afficher() {
        SwingUtilities.invokeLater(() -> fenetre.setVisible(true));
    }

    /** Appelée quand la boucle de jeu se termine : plus aucune commande possible. */
    public void terminer() {
        SwingUtilities.invokeLater(() -> {
            journal.append("--- Partie terminée : vous pouvez fermer la fenêtre. ---\n");
            journal.setCaretPosition(journal.getDocument().getLength());
            partieTerminee = true;
            activerControles(false, false);
        });
    }

    private void fermer() {
        commandes.offer("quitter");
        fenetre.dispose();
    }

    // ------------------------------------------------------------------
    // Construction de l'interface
    // ------------------------------------------------------------------

    private void construire() {
        appliquerApparence();
        fenetre = new JFrame("Le Donjon oublié");
        fenetre.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        fenetre.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                fermer();
            }
        });
        fenetre.setLayout(new BorderLayout(8, 8));
        ((JComponent) fenetre.getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        fenetre.add(creerJournal(), BorderLayout.CENTER);
        fenetre.add(creerPanneauLateral(), BorderLayout.EAST);
        fenetre.add(creerPanneauCommandes(), BorderLayout.SOUTH);
        fenetre.setSize(980, 660);
        fenetre.setMinimumSize(new Dimension(780, 560));
        fenetre.setLocationRelativeTo(null);
    }

    private static void appliquerApparence() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception e) {
            // apparence par défaut
        }
    }

    private JScrollPane creerJournal() {
        journal = new JTextArea();
        journal.setEditable(false);
        journal.setLineWrap(true);
        journal.setWrapStyleWord(true);
        journal.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));
        journal.setMargin(new Insets(8, 8, 8, 8));
        JScrollPane defilement = new JScrollPane(journal);
        defilement.setBorder(BorderFactory.createTitledBorder("Journal d'aventure"));
        return defilement;
    }

    private JPanel creerPanneauLateral() {
        JPanel lateral = new JPanel(new BorderLayout(0, 8));
        lateral.setPreferredSize(new Dimension(280, 0));

        barreVie = new JProgressBar(0, 20);
        barreVie.setStringPainted(true);
        libelleDegats = new JLabel(" ");
        libelleArme = new JLabel(" ");
        libelleCombat = new JLabel(" ");
        JPanel aventurier = groupe("Aventurier", barreVie, libelleDegats, libelleArme, libelleCombat);
        lateral.add(aventurier, BorderLayout.NORTH);

        modeleInventaire = new DefaultListModel<>();
        listeInventaire = new JList<String>(modeleInventaire) {
            @Override
            public String getToolTipText(MouseEvent e) {
                int i = locationToIndex(e.getPoint());
                return (i >= 0 && i < descriptionsObjets.size()) ? descriptionsObjets.get(i) : null;
            }
        };
        listeInventaire.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ToolTipManager.sharedInstance().registerComponent(listeInventaire);
        listeInventaire.addListSelectionListener(e -> mettreAJourBoutonUtiliser());

        boutonUtiliser = new JButton("Utiliser / Équiper");
        boutonUtiliser.setEnabled(false);
        boutonUtiliser.addActionListener(e -> utiliserSelection());

        JPanel inventaire = new JPanel(new BorderLayout(0, 6));
        inventaire.setBorder(BorderFactory.createTitledBorder("Inventaire"));
        inventaire.add(new JScrollPane(listeInventaire), BorderLayout.CENTER);
        inventaire.add(boutonUtiliser, BorderLayout.SOUTH);
        lateral.add(inventaire, BorderLayout.CENTER);
        return lateral;
    }

    private JPanel creerPanneauCommandes() {
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        boutons.add(creerCroix());
        boutons.add(groupe("Partie",
                boutonExploration("Sauvegarder", "sauvegarder"),
                boutonExploration("Charger", "charger")));
        boutons.add(groupe("Combat",
                boutonCombat("Attaquer", "attaquer"),
                boutonCombat("Fuir", "fuir")));

        champCommande = new JTextField();
        champCommande.addActionListener(e -> envoyerSaisie());
        boutonEnvoyer = new JButton("Envoyer");
        boutonEnvoyer.addActionListener(e -> envoyerSaisie());
        JPanel saisie = new JPanel(new BorderLayout(6, 0));
        saisie.add(new JLabel("Commande :"), BorderLayout.WEST);
        saisie.add(champCommande, BorderLayout.CENTER);
        saisie.add(boutonEnvoyer, BorderLayout.EAST);

        JPanel bas = new JPanel(new BorderLayout(0, 8));
        bas.add(boutons, BorderLayout.CENTER);
        bas.add(saisie, BorderLayout.SOUTH);
        return bas;
    }

    private JPanel creerCroix() {
        JPanel croix = new JPanel(new GridLayout(3, 3, 4, 4));
        croix.setBorder(BorderFactory.createTitledBorder("Déplacement"));
        croix.add(new JLabel());
        croix.add(boutonDirection("Nord", "aller nord"));
        croix.add(new JLabel());
        croix.add(boutonDirection("Ouest", "aller ouest"));
        croix.add(boutonDirection("Observer", "observer"));
        croix.add(boutonDirection("Est", "aller est"));
        croix.add(new JLabel());
        croix.add(boutonDirection("Sud", "aller sud"));
        croix.add(new JLabel());
        return croix;
    }

    private JPanel groupe(String titre, JComponent... composants) {
        JPanel panneau = new JPanel(new GridLayout(0, 1, 0, 4));
        panneau.setBorder(BorderFactory.createTitledBorder(titre));
        for (JComponent c : composants) {
            panneau.add(c);
        }
        return panneau;
    }

    private JButton boutonDirection(String libelle, String commande) {
        JButton bouton = boutonExploration(libelle, commande);
        bouton.setPreferredSize(new Dimension(96, 30));
        return bouton;
    }

    private JButton boutonExploration(String libelle, String commande) {
        JButton bouton = new JButton(libelle);
        bouton.addActionListener(e -> envoyer(commande));
        boutonsExploration.add(bouton);
        return bouton;
    }

    private JButton boutonCombat(String libelle, String commande) {
        JButton bouton = new JButton(libelle);
        bouton.addActionListener(e -> envoyer(commande));
        boutonsCombat.add(bouton);
        return bouton;
    }

    // ------------------------------------------------------------------
    // Envoi des commandes
    // ------------------------------------------------------------------

    private void envoyer(String commande) {
        journal.append("> " + commande + "\n");
        commandes.offer(commande);
    }

    private void envoyerSaisie() {
        String texte = champCommande.getText().trim();
        champCommande.setText("");
        if (!texte.isEmpty()) {
            envoyer(texte);
        }
    }

    private void utiliserSelection() {
        int i = listeInventaire.getSelectedIndex();
        if (i >= 0 && i < nomsObjets.size()) {
            envoyer("utiliser " + nomsObjets.get(i));
        }
    }

    // ------------------------------------------------------------------
    // Rafraîchissement des panneaux
    // ------------------------------------------------------------------

    /** Lit l'état du jeu (sur le thread appelant) puis met l'écran à jour. */
    private void rafraichir() {
        Partie p = partie;
        if (p == null) {
            return;
        }
        Joueur joueur = p.getJoueur();
        Inventaire inventaire = joueur.getInventaire();
        Arme equipee = inventaire.getArmeEquipee();

        List<String> noms = new ArrayList<>();
        List<String> libelles = new ArrayList<>();
        List<String> descriptions = new ArrayList<>();
        for (Objet o : inventaire.getObjets()) {
            noms.add(o.getNom());
            libelles.add(o == equipee ? o.getNom() + "  [équipée]" : o.getNom());
            descriptions.add(o.getDescription());
        }

        Combat combat = p.getCombatEnCours();
        String texteCombat = "En exploration";
        if (combat != null) {
            Monstre m = combat.getMonstre();
            texteCombat = "Combat : " + m.getNom() + " " + m.getPointsDeVie()
                    + "/" + m.getPointsDeVieMax() + " PV";
        }

        Instantane instantane = new Instantane(
                joueur.getPointsDeVie(), joueur.getPointsDeVieMax(), joueur.getDegats(),
                equipee != null ? equipee.getNom() : "aucune",
                noms, libelles, descriptions, texteCombat,
                combat != null, p.getEtat() != EtatPartie.EN_COURS);
        SwingUtilities.invokeLater(() -> appliquer(instantane));
    }

    private void appliquer(Instantane s) {
        barreVie.setMaximum(s.pvMax());
        barreVie.setValue(s.pv());
        barreVie.setString(s.pv() + " / " + s.pvMax() + " PV");
        libelleDegats.setText("Dégâts par attaque : " + s.degats());
        libelleArme.setText("Arme équipée : " + s.arme());
        libelleCombat.setText(s.combat());

        int selectionnee = listeInventaire.getSelectedIndex();
        String nomSelectionne = (selectionnee >= 0 && selectionnee < nomsObjets.size())
                ? nomsObjets.get(selectionnee) : null;
        nomsObjets.clear();
        nomsObjets.addAll(s.noms());
        descriptionsObjets.clear();
        descriptionsObjets.addAll(s.descriptions());
        modeleInventaire.clear();
        for (String libelle : s.libelles()) {
            modeleInventaire.addElement(libelle);
        }
        if (nomSelectionne != null) {
            int index = nomsObjets.indexOf(nomSelectionne);
            if (index >= 0) {
                listeInventaire.setSelectedIndex(index);
            }
        }

        partieTerminee = s.termine();
        activerControles(!s.termine() && !s.enCombat(), !s.termine() && s.enCombat());
    }

    private void activerControles(boolean exploration, boolean combat) {
        for (JButton b : boutonsExploration) {
            b.setEnabled(exploration);
        }
        for (JButton b : boutonsCombat) {
            b.setEnabled(combat);
        }
        champCommande.setEnabled(!partieTerminee);
        boutonEnvoyer.setEnabled(!partieTerminee);
        mettreAJourBoutonUtiliser();
    }

    private void mettreAJourBoutonUtiliser() {
        boutonUtiliser.setEnabled(!partieTerminee && listeInventaire.getSelectedIndex() >= 0);
    }
}
