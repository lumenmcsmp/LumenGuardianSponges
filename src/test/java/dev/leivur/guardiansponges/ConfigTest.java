package dev.leivur.guardiansponges;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ConfigTest {
    @Test void defaults() {
        Config c = Config.parse(null);
        assertTrue(c.enabled);
        assertEquals(1000, c.oneIn);
        assertEquals(1, c.amount);
    }

    @Test void oneInOneAlwaysDrops() {
        Config c = Config.parse("{\"oneIn\":1}");
        for (int i = 0; i < 100; i++) assertTrue(c.roll(new Random(i)::nextInt));
    }

    @Test void zeroIsClampedToAlways() {
        Config c = Config.parse("{\"oneIn\":0,\"amount\":999}");
        assertEquals(1, c.oneIn);
        assertEquals(64, c.amount);
        assertTrue(c.roll(new Random(1)::nextInt));
    }

    @Test void disabledNeverDrops() {
        Config c = Config.parse("{\"enabled\":false,\"oneIn\":1}");
        assertFalse(c.roll(new Random(1)::nextInt));
    }

    @Test void rateIsRoughlyOneInN() {
        Config c = Config.parse("{\"oneIn\":10}");
        Random r = new Random(42);
        int hits = 0;
        for (int i = 0; i < 100_000; i++) if (c.roll(r::nextInt)) hits++;
        assertTrue(hits > 9_000 && hits < 11_000, "hits=" + hits);
    }

    @Test void malformedJsonThrows() {
        assertThrows(RuntimeException.class, () -> Config.parse("{oneIn:"));
    }
}
