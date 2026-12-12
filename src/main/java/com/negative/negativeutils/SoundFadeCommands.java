package com.negative.negativeutils;

import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.stream.Stream;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Comando para detener sonidos con una atenuación fija de un segundo. */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class SoundFadeCommands {
    private static final SimpleCommandExceptionType INVALID_SOURCE =
            new SimpleCommandExceptionType(
                    Component.literal("Categoría de sonido no válida.")
            );

    private static final List<String> SOURCE_NAMES = Stream.concat(
            Stream.of("*"),
            Arrays.stream(SoundSource.values()).map(SoundSource::getName)
    ).toList();

    private SoundFadeCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("stopsoundfade")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.argument("targets", EntityArgument.players())
                                        .executes(context -> execute(context, null, null))
                                        .then(
                                                Commands.argument("source", StringArgumentType.word())
                                                        .suggests((context, builder) ->
                                                                SharedSuggestionProvider.suggest(
                                                                        SOURCE_NAMES,
                                                                        builder
                                                                )
                                                        )
                                                        .executes(context -> execute(
                                                                context,
                                                                StringArgumentType.getString(context, "source"),
                                                                null
                                                        ))
                                                        .then(
                                                                Commands.argument(
                                                                                "sound",
                                                                                ResourceLocationArgument.id()
                                                                        )
                                                                        .executes(context -> execute(
                                                                                context,
                                                                                StringArgumentType.getString(
                                                                                        context,
                                                                                        "source"
                                                                                ),
                                                                                ResourceLocationArgument.getId(
                                                                                        context,
                                                                                        "sound"
                                                                                )
                                                                        ))
                                                        )
                                        )
                        )
        );
    }

    private static int execute(
            CommandContext<CommandSourceStack> context,
            String sourceName,
            ResourceLocation sound
    ) throws CommandSyntaxException {
        SoundSource category = parseSource(sourceName);
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "targets");

        for (ServerPlayer player : players) {
            SoundFadeNetwork.fade(player, category, sound);
        }

        String categoryDescription = category == null
                ? "todas las categorías"
                : "la categoría " + category.getName();
        String soundDescription = sound == null
                ? ""
                : " y el sonido " + sound;

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Fade out de 1 segundo iniciado para "
                                + players.size()
                                + (players.size() == 1 ? " jugador" : " jugadores")
                                + " en "
                                + categoryDescription
                                + soundDescription
                                + "."
                ),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static SoundSource parseSource(String sourceName) throws CommandSyntaxException {
        if (sourceName == null || sourceName.equals("*")) {
            return null;
        }

        return Arrays.stream(SoundSource.values())
                .filter(source -> source.getName().equals(sourceName))
                .findFirst()
                .orElseThrow(INVALID_SOURCE::create);
    }
}
