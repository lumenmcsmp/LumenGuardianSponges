package dev.lumenmc.guardiansponges;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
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

    @Test void migratesLegacyConfigOnce(@org.junit.jupiter.api.io.TempDir Path dir) throws Exception {
        Path old = dir.resolve("guardiansponges.json"), neu = dir.resolve("lumenguardiansponges.json");
        Files.writeString(old, "{\"oneIn\":5}");
        assertTrue(Config.migrateLegacy(old, neu));
        assertEquals(5, Config.parse(Files.readString(neu)).oneIn);
        assertTrue(Files.exists(old));
        Files.writeString(neu, "{\"oneIn\":7}");
        assertFalse(Config.migrateLegacy(old, neu));
        assertEquals(7, Config.parse(Files.readString(neu)).oneIn);
    }

    @Test void noLegacyNoMigration(@org.junit.jupiter.api.io.TempDir Path dir) {
        assertFalse(Config.migrateLegacy(dir.resolve("a.json"), dir.resolve("b.json")));
    }
}
