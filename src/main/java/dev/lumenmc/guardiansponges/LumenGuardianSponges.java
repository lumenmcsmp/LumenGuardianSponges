package dev.lumenmc.guardiansponges;

import com.mojang.brigadier.Command;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.entity.monster.Guardian;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.gamerules.GameRules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

public final class LumenGuardianSponges implements ModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("lumenguardiansponges");
    private static Path file;
    private static volatile Config config = new Config();

    @Override
    public void onInitialize() {
        Path dir = FabricLoader.getInstance().getConfigDir();
        file = dir.resolve("lumenguardiansponges.json");
        Config.migrateLegacy(dir.resolve("guardiansponges.json"), file);
        config = Config.load(file, config);
        LOGGER.info("Guardians drop {}x sponge with a 1 in {} chance (enabled={})", config.amount, config.oneIn, config.enabled);

        // ElderGuardian extends Guardian, so exclude it explicitly.
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
            if (!(entity instanceof Guardian) || entity instanceof ElderGuardian) return;
            if (!(entity.level() instanceof ServerLevel level)) return;
            if (!level.getGameRules().get(GameRules.MOB_DROPS)) return;
            Config c = config;
            if (!c.roll(level.getRandom()::nextInt)) return;
            var drop = new ItemEntity(level, entity.getX(), entity.getY() + 0.5, entity.getZ(),
                    new ItemStack(Items.SPONGE, c.amount));
            drop.setDefaultPickUpDelay();
            level.addFreshEntity(drop);
        });

        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) ->
        {
            var reload = Commands.literal("reload").executes(ctx -> {
                Config previous = config;
                config = Config.load(file, previous);
                if (config == previous) {
                    ctx.getSource().sendFailure(Component.literal(
                            "LumenGuardianSponges: could not read the config (see log), keeping the previous settings"));
                    return 0;
                }
                ctx.getSource().sendSuccess(() -> Component.literal(
                        "LumenGuardianSponges: 1 in " + config.oneIn + ", amount " + config.amount
                                + (config.enabled ? "" : " (disabled)")), true);
                return Command.SINGLE_SUCCESS;
            });
            var node = dispatcher.register(Commands.literal("lumenguardiansponges")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .then(reload));
            // Old command name kept as an alias. A redirect does not inherit the target's requirement.
            dispatcher.register(Commands.literal("guardiansponges")
                    .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                    .redirect(node));
        });
    }
}
