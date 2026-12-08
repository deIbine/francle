package fr.francle.ui;

import fr.francle.donnees.Departement;
import fr.francle.donnees.RegionFr;
import fr.francle.jeu.Bonus;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

// Les contours des départements, et la carte du bonus : dessin ajusté au composant, clic reconnu
class CarteDepartementsTest {

    private static final LocalDate JOUR = LocalDate.of(2030, 3, 10);

    private static Departement departement(String code) {
        return Departement.parCode(code).orElseThrow();
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(RegionFr.class)
    @DisplayName("Chaque région a ses contours : un tracé pour chacun de ses départements, et rien d'autre")
    void contoursDeChaqueRegion(RegionFr region) {
        Contours contours = Contours.de(region);

        assertEquals(region.getDepartements(), List.copyOf(contours.formes().keySet()));
        for (var forme : contours.formes().values()) {
            Rectangle2D cadre = forme.getBounds2D();
            assertFalse(cadre.isEmpty());
            // dans le rectangle annoncé par le fichier (à l'arrondi près)
            assertTrue(cadre.getMinX() >= -1 && cadre.getMaxX() <= contours.largeur() + 1, region.name());
            assertTrue(cadre.getMinY() >= -1 && cadre.getMaxY() <= contours.hauteur() + 1, region.name());
        }
        assertEquals(region == RegionFr.ILE_DE_FRANCE, contours.zoom().isPresent());
    }

    @Test
    @DisplayName("Règle pair-impair : un tracé à l'intérieur d'un autre est un trou (une enclave), un tracé à côté une île")
    void trousEtIles() {
        // un carré de 100 percé d'un carré de 20 en son milieu, et une île de 10 à côté
        var forme = Contours.forme(List.of(
                new int[]{0, 0, 100, 0, 100, 100, 0, 100},
                new int[]{40, 40, 60, 40, 60, 60, 40, 60},
                new int[]{200, 0, 210, 0, 210, 10, 200, 10}));

        assertTrue(forme.contains(10, 10));
        assertFalse(forme.contains(50, 50), "le trou");
        assertTrue(forme.contains(205, 5), "l'île");
        assertFalse(forme.contains(150, 5));
    }

    @Test
    @DisplayName("ajuster fait tenir la source dans le cadre, centrée, sans la déformer")
    void ajuster() {
        AffineTransform transformation = CarteDepartements.ajuster(new Rectangle2D.Double(0, 0, 2000, 1000),
                new Rectangle(10, 10, 400, 400));

        assertEquals(new Point2D.Double(10, 110), transformation.transform(new Point2D.Double(0, 0), null));
        assertEquals(new Point2D.Double(410, 310), transformation.transform(new Point2D.Double(2000, 1000), null));
    }

    // tous les départements trouvés en balayant le composant, pixel par pixel
    private static Set<Departement> balayer(CarteDepartements carte) {
        Set<Departement> trouves = new HashSet<>();
        for (int y = 0; y < carte.getHeight(); y++) {
            for (int x = 0; x < carte.getWidth(); x++) {
                carte.departementSous(new Point(x, y)).ifPresent(trouves::add);
            }
        }
        return trouves;
    }

    private static CarteDepartements carte(RegionFr region, List<Departement> clics) {
        CarteDepartements carte = new CarteDepartements(clics::add);
        carte.setSize(400, 220);
        carte.montrer(Bonus.duJour(region, JOUR));
        return carte;
    }

    @Test
    @DisplayName("Chaque département de la carte se trouve sous au moins un pixel, et seulement eux")
    void toutesLesFormesSontCliquables() {
        CarteDepartements carte = carte(RegionFr.OCCITANIE, new ArrayList<>());

        assertEquals(Set.copyOf(RegionFr.OCCITANIE.getDepartements()), balayer(carte));
        assertEquals(Optional.empty(), carte.departementSous(new Point(0, 0)));
    }

    @Test
    @DisplayName("Île-de-France : Paris est assez grand dans l'encart zoomé pour être cliqué facilement")
    void encartDeParis() {
        CarteDepartements carte = carte(RegionFr.ILE_DE_FRANCE, new ArrayList<>());

        assertEquals(Set.copyOf(RegionFr.ILE_DE_FRANCE.getDepartements()), balayer(carte));
        int pixelsDeParis = 0;
        for (int y = 0; y < carte.getHeight(); y++) {
            for (int x = 0; x < carte.getWidth(); x++) {
                if (carte.departementSous(new Point(x, y)).equals(Optional.of(departement("75")))) {
                    pixelsDeParis++;
                }
            }
        }
        // sans l'encart, Paris ne couvrirait qu'une dizaine de pixels ; avec, plusieurs centaines
        assertTrue(pixelsDeParis > 400, "Paris : " + pixelsDeParis + " pixels");
    }

    @Test
    @DisplayName("Au clavier, les flèches passent d'un département encore à jouer à l'autre, Entrée choisit")
    void clavier() {
        List<Departement> choix = new ArrayList<>();
        Bonus bonus = new Bonus(RegionFr.BRETAGNE, RegionFr.BRETAGNE.getDepartements(), Bonus.Question.CHOIX);
        bonus.repondre(departement("29"), departement("29"));
        CarteDepartements carte = new CarteDepartements(choix::add);
        carte.setSize(400, 220);
        carte.montrer(bonus);

        // dans l'ordre des numéros, sans le Finistère, qui a déjà sa réponse ; après le dernier, le premier
        carte.deplacer(1);
        assertEquals(Optional.of(departement("22")), carte.getVise());
        carte.deplacer(1);
        assertEquals(Optional.of(departement("35")), carte.getVise());
        carte.deplacer(1);
        carte.deplacer(1);
        assertEquals(Optional.of(departement("22")), carte.getVise());
        carte.deplacer(-1);
        assertEquals(Optional.of(departement("56")), carte.getVise());
        carte.choisirVise();

        assertEquals(List.of(departement("56")), choix);
    }

    @Test
    @DisplayName("Mode C : le département choisi est retenu, puis oublié après la réponse")
    void choisir() {
        CarteDepartements carte = new CarteDepartements(d -> {});
        carte.montrer(new Bonus(RegionFr.BRETAGNE, RegionFr.BRETAGNE.getDepartements(), Bonus.Question.CHOIX));

        carte.choisir(departement("35"));
        assertEquals(Optional.of(departement("35")), carte.getChoisi());
        carte.montrerReponse(null);
        assertEquals(Optional.empty(), carte.getChoisi());
    }

    @Test
    @DisplayName("Un département raté est rayé, un trouvé ne l'est pas : la couleur seule ne les distingue pas")
    void ratesRayes() {
        Bonus bonus = new Bonus(RegionFr.BRETAGNE, RegionFr.BRETAGNE.getDepartements(), Bonus.Question.CHOIX);
        bonus.repondre(departement("29"), departement("29"));       // trouvé
        bonus.repondre(departement("35"), departement("22"));       // raté
        CarteDepartements carte = new CarteDepartements(d -> {});
        carte.setSize(400, 220);
        carte.montrer(bonus);
        BufferedImage image = new BufferedImage(400, 220, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = image.createGraphics();
        carte.paint(g2);
        g2.dispose();

        assertTrue(couleursSous(carte, image, departement("35")).contains(CarteDepartements.RAYURES.getRGB()));
        assertFalse(couleursSous(carte, image, departement("29")).contains(CarteDepartements.RAYURES.getRGB()));
    }

    // les couleurs des pixels dessinés à l'intérieur de ce département
    private static Set<Integer> couleursSous(CarteDepartements carte, BufferedImage image, Departement departement) {
        Set<Integer> couleurs = new HashSet<>();
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                if (carte.departementSous(new Point(x, y)).equals(Optional.of(departement))) {
                    couleurs.add(image.getRGB(x, y));
                }
            }
        }
        return couleurs;
    }

    @Test
    @DisplayName("Avant d'avoir une taille, la carte ne trouve rien (et ne plante pas)")
    void sansTaille() {
        CarteDepartements carte = new CarteDepartements(d -> {});
        carte.montrer(Bonus.duJour(RegionFr.BRETAGNE, JOUR));

        assertEquals(Optional.empty(), carte.departementSous(new Point(5, 5)));
    }

    @Test
    @DisplayName("Dans chaque thème, le département à nommer se détache nettement des autres")
    void palettes() {
        // au moins 3:1, le minimum des règles d'accessibilité pour un repère graphique (4,37 en clair, 4,01 en sombre)
        for (CarteDepartements.Palette palette : List.of(CarteDepartements.CLAIRE, CarteDepartements.SOMBRE)) {
            double rapport = Contraste.rapport(palette.demande(), palette.fond());
            assertTrue(rapport >= 3, palette + " : " + rapport);
        }
        // les bords des départements se voient sur leur fond : au moins 3:1 aussi (3,07 en clair, 3,10 en sombre)
        for (CarteDepartements.Palette palette : List.of(CarteDepartements.CLAIRE, CarteDepartements.SOMBRE)) {
            double rapport = Contraste.rapport(palette.trait(), palette.fond());
            assertTrue(rapport >= 3, palette + " : bords " + rapport);
        }
        // le fond du thème sombre n'éblouit pas : bien moins lumineux que celui du thème clair
        assertTrue(Contraste.luminance(CarteDepartements.SOMBRE.fond())
                < Contraste.luminance(CarteDepartements.CLAIRE.fond()) / 2);
    }

    @Test
    @DisplayName("Le focus du clavier se voit sur chaque couleur de la carte, dans les deux thèmes")
    void anneauDuFocus() {
        for (CarteDepartements.Palette palette : List.of(CarteDepartements.CLAIRE, CarteDepartements.SOMBRE)) {
            for (Color dessous : List.of(palette.fond(), palette.survol(), palette.demande(),
                    CarteDepartements.TROUVE, CarteDepartements.RATE)) {
                // des deux traits de l'anneau, le mieux contrasté (le moins bon des cas : 4,56:1 sur le rouge des ratés)
                double rapport = Math.max(Contraste.rapport(CarteDepartements.FOCUS_FONCE, dessous),
                        Contraste.rapport(CarteDepartements.FOCUS_CLAIR, dessous));
                assertTrue(rapport >= 3, palette + ", " + dessous + " : " + rapport);
            }
        }
    }
}
