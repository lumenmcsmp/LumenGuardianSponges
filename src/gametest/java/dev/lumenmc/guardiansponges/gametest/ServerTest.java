package dev.lumenmc.guardiansponges.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.AABB;

import java.nio.file.Files;
import java.nio.file.Path;

/** Headless server test (./gradlew runServerTest). */
public class ServerTest implements ModInitializer {
    private int ticks;
    private boolean failed;

    @Override
    public void onInitialize() {
        if (!Boolean.getBoolean("lumenguardiansponges.servertest")) return;
        ServerTickEvents.END_SERVER_TICK.register(this::tick);
    }

    private void check(boolean ok, String what) {
        System.out.println("[ServerTest] " + (ok ? "PASS " : "FAIL ") + what);
        if (!ok) failed = true;
    }

    private void tick(MinecraftServer server) {
        if (++ticks == 2) server.overworld().setChunkForced(0, 0, true);
        if (ticks != 40) return;
        try {
            run(server);
        } catch (Throwable t) {
            t.printStackTrace();
            failed = true;
        }
        System.out.println("[ServerTest] " + (failed ? "FAILED" : "ALL OK"));
        server.halt(false);
        Runtime.getRuntime().halt(failed ? 1 : 0);
    }

    /** Spawns a mob, kills it (twice) and returns how many sponges appeared. */
    private int sponges(ServerLevel level, EntityType<? extends Mob> type) {
        AABB area = new AABB(-8, -64, -8, 16, -40, 16);
        level.getEntitiesOfClass(ItemEntity.class, area).forEach(ItemEntity::discard);
        Mob m = type.create(level, EntitySpawnReason.COMMAND);
        m.setPos(4.5, -60, 4.5);
        level.addFreshEntity(m);
        m.kill(level);
        m.kill(level);
        int n = level.getEntitiesOfClass(ItemEntity.class, area).stream()
                .filter(e -> e.getItem().is(Items.SPONGE)).mapToInt(e -> e.getItem().getCount()).sum();
        m.discard();
        return n;
    }

    private boolean runs(MinecraftServer server, CommandSourceStack src, String command) {
        try {
            return server.getCommands().getDispatcher().execute(command, src) > 0;
        } catch (CommandSyntaxException e) {
            return false;
        }
    }

    private void run(MinecraftServer server) throws Exception {
        ServerLevel level = server.overworld();
        Path config = FabricLoader.getInstance().getConfigDir().resolve("lumenguardiansponges.json");
        CommandSourceStack op = server.createCommandSourceStack();
        CommandSourceStack nobody = FakePlayer.get(level).createCommandSourceStack();

        Files.writeString(config, "{\"oneIn\":1,\"amount\":3}");
        check(runs(server, op, "lumenguardiansponges reload"), "op can reload");
        check(!runs(server, nobody, "lumenguardiansponges reload"), "non-op cannot reload");
        check(runs(server, op, "guardiansponges reload"), "op can reload through the alias");
        check(!runs(server, nobody, "guardiansponges reload"), "non-op cannot reload through the alias");

        check(sponges(level, EntityTypes.GUARDIAN) == 3, "guardian drops amount, once");
        check(sponges(level, EntityTypes.ELDER_GUARDIAN) == 0, "elder guardian drops none from this mod");
        check(sponges(level, EntityTypes.DROWNED) == 0, "other mobs drop none");

        level.getGameRules().set(GameRules.MOB_DROPS, false, server);
        check(sponges(level, EntityTypes.GUARDIAN) == 0, "mob_drops=false: no sponge");
        level.getGameRules().set(GameRules.MOB_DROPS, true, server);

        Files.writeString(config, "{oneIn:");
        check(!runs(server, op, "lumenguardiansponges reload"), "broken config: reload reports failure");
        check(Files.readString(config).equals("{oneIn:"), "broken config left untouched");
        check(sponges(level, EntityTypes.GUARDIAN) == 3, "broken config: previous settings kept");
    }
}
