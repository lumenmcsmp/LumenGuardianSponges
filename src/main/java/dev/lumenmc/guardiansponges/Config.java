package dev.lumenmc.guardiansponges;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.IntUnaryOperator;

/** Settings at config/lumenguardiansponges.json. */
public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Master switch. */
    public boolean enabled = true;
    /** A guardian drops a sponge with a 1 in N chance (1 = always). */
    public int oneIn = 1000;
    /** Sponges dropped when the roll succeeds. */
    public int amount = 1;

    /** Fixes out-of-range values. Returns true if anything changed. */
    public boolean clamp() {
        boolean changed = false;
        if (oneIn < 1) { oneIn = 1; changed = true; }
        if (amount < 1) { amount = 1; changed = true; }
        if (amount > 64) { amount = 64; changed = true; }
        return changed;
    }

    public boolean roll(IntUnaryOperator nextInt) {
        return enabled && nextInt.applyAsInt(oneIn) == 0;
    }

    /** One-time copy of the pre-rename config. Never overwrites the new file and never deletes the old one. */
    public static boolean migrateLegacy(Path legacy, Path target) {
        try {
            if (Files.exists(target) || !Files.exists(legacy)) return false;
            Files.createDirectories(target.getParent());
            Files.copy(legacy, target);
            return true;
        } catch (IOException e) {
            LumenGuardianSponges.LOGGER.error("Could not migrate {} to {}", legacy, target, e);
            return false;
        }
    }

    /** Parses JSON; null/blank gives defaults. Throws on malformed JSON. */
    public static Config parse(String json) {
        Config c = json == null || json.isBlank() ? null : GSON.fromJson(json, Config.class);
        if (c == null) c = new Config();
        c.clamp();
        return c;
    }

    /** Reads the file (creating it with defaults if missing). On bad JSON keeps {@code fallback} and leaves the file alone. */
    public static Config load(Path file, Config fallback) {
        try {
            if (Files.exists(file)) {
                Config c = parse(Files.readString(file));
                return c;
            }
            Config c = new Config();
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(c));
            return c;
        } catch (IOException | RuntimeException e) {
            LumenGuardianSponges.LOGGER.error("Could not read {}, keeping the previous settings", file, e);
            return fallback;
        }
    }
}
