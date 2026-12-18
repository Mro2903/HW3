package il.ac.tau.cs.software1;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import il.ac.tau.cs.software1.collections.CollectionsExercise;
import il.ac.tau.cs.software1.components.IComponent;
import il.ac.tau.cs.software1.core.GameObject;
import il.ac.tau.cs.software1.core.GameObjects;
import il.ac.tau.cs.software1.inventory.Inventory;
import il.ac.tau.cs.software1.inventory.InventoryComponent;
import il.ac.tau.cs.software1.pacman.PacmanBonus;
import il.ac.tau.cs.software1.pacman.PacmanBonusCherry;
import il.ac.tau.cs.software1.pacman.PacmanBonusDot;
import il.ac.tau.cs.software1.pacman.PacmanGameObject;
import il.ac.tau.cs.software1.pacman.PacmanGridComponent;
import il.ac.tau.cs.software1.pacman.PacmanObstacle;
import il.ac.tau.cs.software1.pacman.PacmanPlayer;
import il.ac.tau.cs.software1.polynomial.Polynomial;

class EdgeCasesTest {

    private static final double EPSILON = 1e-9;

    // ============================================================ Part A

    @Test
    void partA_zeroPolynomialVariantsAndLargeIndices() {
        Polynomial pDefault = new Polynomial();
        Polynomial pZeros = new Polynomial(new double[]{0.0, 0.0, 0.0});
        Polynomial pNegZeros = new Polynomial(new double[]{-0.0, -0.0});

        for (Polynomial p : List.of(pDefault, pZeros, pNegZeros)) {
            assertEquals(0, p.getDegree());
            assertEquals(0.0, p.getCoefficient(0), EPSILON);
            assertEquals(0.0, p.getCoefficient(1), EPSILON);
            assertEquals(0.0, p.getCoefficient(1000), EPSILON);
            assertEquals(0.0, p.computePolynomial(0.0), EPSILON);
            assertEquals(0.0, p.computePolynomial(-42.5), EPSILON);
            assertEquals(0, p.getFirstDerivation().getDegree());
            assertFalse(p.isExtrema(0.0));
            assertFalse(p.isExtrema(5.0));
        }
    }

    @Test
    void partA_setCoefficientEdgeCases() {
        Polynomial p = new Polynomial(new double[]{1.0, 0.0, 0.0, 4.0});
        assertEquals(3, p.getDegree());

        // Setting beyond degree to 0.0 or -0.0 must not change degree
        p.setCoefficient(10, 0.0);
        p.setCoefficient(12, -0.0);
        assertEquals(3, p.getDegree());
        assertEquals(0.0, p.getCoefficient(10), EPSILON);

        // Clearing highest term collapses intermediate zeros down to degree 0
        p.setCoefficient(3, 0.0);
        assertEquals(0, p.getDegree());
        assertEquals(1.0, p.getCoefficient(0), EPSILON);

        // Clearing constant term yields degree 0 zero polynomial
        p.setCoefficient(0, 0.0);
        assertEquals(0, p.getDegree());
        assertEquals(0.0, p.getCoefficient(0), EPSILON);

        // Growing beyond degree leaves intermediate zeros and old coefficients intact
        p.setCoefficient(0, 2.5);
        p.setCoefficient(5, -3.0);
        assertEquals(5, p.getDegree());
        assertEquals(2.5, p.getCoefficient(0), EPSILON);
        assertEquals(0.0, p.getCoefficient(3), EPSILON);
        assertEquals(-3.0, p.getCoefficient(5), EPSILON);

        // Setting lower coefficient doesn't alter degree
        p.setCoefficient(2, 7.0);
        assertEquals(5, p.getDegree());
        assertEquals(7.0, p.getCoefficient(2), EPSILON);

        // Setting highest term to -0.0 drops degree to 2
        p.setCoefficient(5, -0.0);
        assertEquals(2, p.getDegree());
        assertEquals(7.0, p.getCoefficient(2), EPSILON);
    }

    @Test
    void partA_addsAndMultiplyReturnFreshInstancesAndHandleCancellation() {
        Polynomial p = new Polynomial(new double[]{1.0, -2.0, 3.0, 4.0});
        Polynomial negP = p.multiply(-1.0);
        Polynomial zero = p.adds(negP);

        assertEquals(0, zero.getDegree());
        assertEquals(0.0, zero.getCoefficient(0), EPSILON);
        assertEquals(4.0, p.getCoefficient(3), EPSILON);

        // Adding zero or multiplying by 1 must return a distinct Polynomial object
        Polynomial copyByAdd = p.adds(new Polynomial());
        Polynomial copyByMul = p.multiply(1.0);
        assertNotSame(p, copyByAdd);
        assertNotSame(p, copyByMul);
        copyByAdd.setCoefficient(10, 99.0);
        copyByMul.setCoefficient(10, 88.0);
        assertEquals(3, p.getDegree());
        assertEquals(0.0, p.getCoefficient(10), EPSILON);

        // Partial cancellation of highest powers
        Polynomial q = new Polynomial(new double[]{5.0, 0.0, -3.0, -4.0});
        Polynomial sum = p.adds(q); // 6 - 2x
        assertEquals(1, sum.getDegree());
        assertEquals(6.0, sum.getCoefficient(0), EPSILON);
        assertEquals(-2.0, sum.getCoefficient(1), EPSILON);

        // Self-addition and multiplication by -0.0
        Polynomial doubled = p.adds(p);
        assertEquals(8.0, doubled.getCoefficient(3), EPSILON);
        assertEquals(0, p.multiply(-0.0).getDegree());
    }

    @Test
    void partA_computeDerivativesAndExtrema() {
        // 1 + 2x + 3x^2 + 4x^3
        Polynomial cubic = new Polynomial(new double[]{1.0, 2.0, 3.0, 4.0});
        assertEquals(1.0, cubic.computePolynomial(0.0), EPSILON);
        assertEquals(10.0, cubic.computePolynomial(1.0), EPSILON);
        assertEquals(-2.0, cubic.computePolynomial(-1.0), EPSILON);

        Polynomial d1 = cubic.getFirstDerivation(); // 2 + 6x + 12x^2
        Polynomial d2 = d1.getFirstDerivation();    // 6 + 24x
        Polynomial d3 = d2.getFirstDerivation();    // 24
        Polynomial d4 = d3.getFirstDerivation();    // 0
        assertEquals(2, d1.getDegree());
        assertEquals(1, d2.getDegree());
        assertEquals(0, d3.getDegree());
        assertEquals(24.0, d3.getCoefficient(0), EPSILON);
        assertEquals(0, d4.getDegree());
        assertEquals(0.0, d4.getCoefficient(0), EPSILON);

        // Local maximum: -(x + 3)^2 + 5 = -4 - 6x - x^2
        Polynomial maxParabola = new Polynomial(new double[]{-4.0, -6.0, -1.0});
        assertTrue(maxParabola.isExtrema(-3.0));
        assertFalse(maxParabola.isExtrema(0.0));

        // Linear and constant have zero second derivative -> never extrema
        assertFalse(new Polynomial(new double[]{1.0, 2.0}).isExtrema(0.0));
        assertFalse(new Polynomial(new double[]{5.0}).isExtrema(0.0));

        // Cubic x^3 - 3x has extrema at 1 and -1, inflection at 0
        Polynomial wave = new Polynomial(new double[]{0.0, -3.0, 0.0, 1.0});
        assertTrue(wave.isExtrema(1.0));
        assertTrue(wave.isExtrema(-1.0));
        assertFalse(wave.isExtrema(0.0));

        // Quartic x^4 has 0 first AND 0 second derivative at x = 0 -> false per spec
        Polynomial quartic = new Polynomial(new double[]{0.0, 0.0, 0.0, 0.0, 1.0});
        assertFalse(quartic.isExtrema(0.0));
    }

    // ============================================================ Part B

    private static List<String> runMain(String fqcn, String... args) throws Exception {
        Class<?> cls = Class.forName(fqcn);
        Method main = cls.getMethod("main", String[].class);
        PrintStream oldOut = System.out;
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        System.setOut(new PrintStream(baos));
        try {
            main.invoke(null, (Object) args);
        } finally {
            System.out.flush();
            System.setOut(oldOut);
        }
        return baos.toString().lines().toList();
    }

    @Test
    void partB_riddlesEdgeInputs() throws Exception {
        assertEquals(List.of("B", "A1", "0", "A2"),
                runMain("il.ac.tau.cs.software1.riddle.a.B", "0"));
        assertEquals(List.of("B", "A1", "-77", "A2"),
                runMain("il.ac.tau.cs.software1.riddle.a.B", "-77"));
        assertEquals(List.of("B", "A1", String.valueOf(Integer.MAX_VALUE), "A2"),
                runMain("il.ac.tau.cs.software1.riddle.a.B", String.valueOf(Integer.MAX_VALUE)));
        assertEquals(List.of("B", "A1", String.valueOf(Integer.MIN_VALUE), "A2"),
                runMain("il.ac.tau.cs.software1.riddle.a.B", String.valueOf(Integer.MIN_VALUE)));

        assertEquals(List.of("", "***", "mid", "***", ""),
                runMain("il.ac.tau.cs.software1.riddle.b.C", "", "mid", ""));
        assertEquals(List.of("same", "***", "same", "***", "same"),
                runMain("il.ac.tau.cs.software1.riddle.b.C", "same", "same", "same"));

        List<String> c1 = runMain("il.ac.tau.cs.software1.riddle.c.B");
        List<String> c2 = runMain("il.ac.tau.cs.software1.riddle.c.B");
        assertEquals("success!", c1.get(c1.size() - 1));
        assertEquals(c1, c2);

        assertEquals(List.of("210"),
                runMain("il.ac.tau.cs.software1.riddle.d.A"));
    }

    // ============================================================ Part C

    private static class DummyObject extends GameObject {
        @Override
        public void update() {
        }
    }

    private static class BaseComp implements IComponent {
    }

    private static class SubComp extends BaseComp {
    }

    @Test
    void partC_gameObjectComponentOrderAndNullSafety() {
        GameObject obj = new DummyObject();
        BaseComp base = new BaseComp();
        SubComp sub = new SubComp();

        // Adding null must not break subsequent getComponent lookups
        obj.addComponent(null);
        obj.addComponent(base);
        obj.addComponent(sub);

        assertSame(base, obj.getComponent(BaseComp.class));
        assertSame(sub, obj.getComponent(SubComp.class));
        assertSame(obj.getTransformComponent(), obj.getComponent(IComponent.class));
    }

    @Test
    void partC_pacmanPlayerHasNoInventoryFieldOrGetterAndHandlesMixedWeights() throws Exception {
        for (Method m : PacmanPlayer.class.getDeclaredMethods()) {
            assertFalse(m.getName().equals("getInventoryComponent"),
                    "getInventoryComponent must be removed");
        }
        for (Field f : PacmanPlayer.class.getDeclaredFields()) {
            assertFalse(InventoryComponent.class.isAssignableFrom(f.getType()),
                    "PacmanPlayer must not have an InventoryComponent field");
        }

        PacmanPlayer player = new PacmanPlayer(new PacmanGridComponent(1, 1));
        // 4 cherries = weight 8.0, score 120
        for (int i = 0; i < 4; i++) {
            player.onHit(new PacmanBonusCherry(new PacmanGridComponent(1, 1)));
        }
        // 1 dot = weight 9.0, score 130
        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        // Next cherry (weight 2.0) exceeds 10.0 so must be rejected
        PacmanBonusCherry rejectedCherry = new PacmanBonusCherry(new PacmanGridComponent(2, 2));
        player.onHit(rejectedCherry);
        assertEquals(130, player.getScore());

        // Another dot (weight 1.0) brings weight to exactly 10.0 so must be accepted
        player.onHit(new PacmanBonusDot(new PacmanGridComponent(1, 1)));
        Inventory inv = player.getComponent(InventoryComponent.class).getInventory();
        assertEquals(6, inv.getCurrentCount());
        assertEquals(10.0f, inv.getTotalWeight());
        assertEquals(140, player.getScore());
    }

    @Test
    void partC_findAllUnmodifiableSubtypeAndNullElements() {
        PacmanBonusDot dot = new PacmanBonusDot(new PacmanGridComponent(0, 0));
        PacmanObstacle wall = new PacmanObstacle(new PacmanGridComponent(1, 0));
        PacmanBonusCherry cherry = new PacmanBonusCherry(new PacmanGridComponent(2, 0));

        List<PacmanGameObject> unmodifiable = List.of(dot, wall, cherry);
        List<PacmanBonus> bonuses = GameObjects.findAll(unmodifiable, PacmanBonus.class);
        assertEquals(List.of(dot, cherry), bonuses);
        assertNotSame(unmodifiable, bonuses);

        List<GameObject> withNull = new ArrayList<>();
        withNull.add(null);
        withNull.add(cherry);
        withNull.add(null);
        List<PacmanBonusCherry> cherries = GameObjects.findAll(withNull, PacmanBonusCherry.class);
        assertEquals(List.of(cherry), cherries);
    }

    // ============================================================ Part D

    @Test
    void partD_processDictsEdgeCases() {
        // Key mapped only to empty sets -> 0; empty map in list; empty string key
        List<Map<Character, Set<String>>> dicts1 = List.of(
                Collections.emptyMap(),
                Map.of('e', Set.of(), 'z', Set.of("")),
                Map.of('e', Set.of(), 'z', Set.of("", "a")),
                Map.of('z', Set.of("b"), 'm', Set.of("k"))
        );
        assertEquals(Map.of('e', 0, 'z', 2, 'm', 1), CollectionsExercise.processDicts(dicts1));

        // Empty set in one dict and non-empty in another -> 1
        List<Map<Character, Set<String>>> dicts2 = List.of(
                Map.of('a', Set.of("x"), 'b', Set.of()),
                Map.of('a', Set.of(), 'b', Set.of("y"))
        );
        assertEquals(Map.of('a', 1, 'b', 1), CollectionsExercise.processDicts(dicts2));

        // Tie between two strings for the same key
        List<Map<Character, Set<String>>> dicts3 = List.of(
                Map.of('t', Set.of("u", "v")),
                Map.of('t', Set.of("u", "v"))
        );
        assertEquals(Map.of('t', 2), CollectionsExercise.processDicts(dicts3));
    }

    @Test
    void partD_weirdSortEdgeCases() {
        // Empty and single-element lists
        List<Integer> empty = List.of();
        List<Integer> sortedEmpty = CollectionsExercise.weirdSort(empty, 2);
        assertTrue(sortedEmpty.isEmpty());
        assertNotSame(empty, sortedEmpty);

        List<Integer> single = List.of(42);
        assertEquals(List.of(42), CollectionsExercise.weirdSort(single, 5));

        // p = 2: odd numbers (rem 1 -> cos(1)) come before even numbers (rem 0 -> cos(0))
        List<Integer> parityInput = List.of(0, 2, 5, 4, 3, 1, 6);
        assertEquals(List.of(5, 3, 1, 0, 2, 4, 6), CollectionsExercise.weirdSort(parityInput, 2));

        // Duplicates and same remainders preserve exact relative order
        List<Integer> withDups = List.of(10, 3, 17, 3, 0, 7, 14);
        // Remainders mod 7: 3, 3, 3, 3, 0, 0, 0 -> order within rem 3 is [10, 3, 17, 3], rem 0 is [0, 7, 14]
        assertEquals(List.of(10, 3, 17, 3, 0, 7, 14), CollectionsExercise.weirdSort(withDups, 7));

        // Large prime and Integer.MAX_VALUE
        List<Integer> large = List.of(0, Integer.MAX_VALUE, 101);
        List<Integer> sortedLarge = CollectionsExercise.weirdSort(large, 101);
        assertEquals(List.of(Integer.MAX_VALUE, 0, 101), sortedLarge);
    }
}
