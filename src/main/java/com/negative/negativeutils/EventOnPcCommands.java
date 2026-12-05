package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Comandos para administrar la lista de jugadores protegidos por EventOnPC. */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class EventOnPcCommands {
    private EventOnPcCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("negativeutils")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("eventonpc")
                                .then(Commands.argument("jugadores", EntityArgument.players())
                                        .executes(context -> addPlayers(
                                                context,
                                                EntityArgument.getPlayers(context, "jugadores")
                                        )))
                                .then(Commands.literal("lista")
                                        .executes(EventOnPcCommands::listPlayers))
                                .then(Commands.literal("quitar")
                                        .then(Commands.argument("jugadores", EntityArgument.players())
                                                .executes(context -> removePlayers(
                                                        context,
                                                        EntityArgument.getPlayers(context, "jugadores")
                                                ))))
                                .then(Commands.literal("radio")
                                        .executes(EventOnPcCommands::showRadius)
                                        .then(Commands.argument(
                                                        "bloques",
                                                        DoubleArgumentType.doubleArg(
                                                                EventOnPcSavedData.MIN_FIELD_RADIUS,
                                                                EventOnPcSavedData.MAX_FIELD_RADIUS
                                                        )
                                                )
                                                .executes(context -> setRadius(
                                                        context,
                                                        DoubleArgumentType.getDouble(context, "bloques")
                                                )))
                                        .then(Commands.literal("predeterminado")
                                                .executes(EventOnPcCommands::resetRadius)))
                        )
        );
    }

    private static int showRadius(CommandContext<CommandSourceStack> context) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        String radius = formatRadius(data.getFieldRadius());
        context.getSource().sendSuccess(
                () -> Component.literal("Radio actual del campo de fuerza: " + radius + " bloques."),
                false
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int setRadius(
            CommandContext<CommandSourceStack> context,
            double radius
    ) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        data.setFieldRadius(radius);
        String formattedRadius = formatRadius(data.getFieldRadius());
        context.getSource().sendSuccess(
                () -> Component.literal("Radio del campo de fuerza establecido en "
                        + formattedRadius + " bloques."),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static int resetRadius(CommandContext<CommandSourceStack> context) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        data.resetFieldRadius();
        String formattedRadius = formatRadius(data.getFieldRadius());
        context.getSource().sendSuccess(
                () -> Component.literal("Radio del campo de fuerza restablecido a "
                        + formattedRadius + " bloques."),
                true
        );
        return Command.SINGLE_SUCCESS;
    }

    private static String formatRadius(double radius) {
        return String.format(java.util.Locale.ROOT, "%.2f", radius);
    }

    private static int addPlayers(
            CommandContext<CommandSourceStack> context,
            Collection<ServerPlayer> players
    ) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        int added = 0;

        for (ServerPlayer player : players) {
            if (data.add(player)) {
                added++;
            }
        }

        String message = added == 0
                ? "Los jugadores seleccionados ya estaban en la lista. Total protegido: "
                        + data.getPlayers().size() + "."
                : "Campo de fuerza activado para " + added
                        + (added == 1 ? " jugador." : " jugadores.")
                        + " Total protegido: " + data.getPlayers().size() + ".";
        context.getSource().sendSuccess(() -> Component.literal(message), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int removePlayers(
            CommandContext<CommandSourceStack> context,
            Collection<ServerPlayer> players
    ) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        int removed = 0;

        for (ServerPlayer player : players) {
            if (data.remove(player.getUUID())) {
                removed++;
            }
        }

        String message = removed == 0
                ? "Ninguno de los jugadores seleccionados tenía el campo de fuerza activo."
                : "Campo de fuerza retirado de " + removed
                        + (removed == 1 ? " jugador." : " jugadores.")
                        + " Total protegido: " + data.getPlayers().size() + ".";
        context.getSource().sendSuccess(() -> Component.literal(message), true);
        return Command.SINGLE_SUCCESS;
    }

    private static int listPlayers(CommandContext<CommandSourceStack> context) {
        EventOnPcSavedData data = EventOnPcSavedData.get(context.getSource().getServer());
        List<EventOnPcSavedData.ProtectedPlayer> players = new ArrayList<>(data.getPlayers());

        if (players.isEmpty()) {
            context.getSource().sendSuccess(
                    () -> Component.literal("No hay jugadores con campo de fuerza activo."),
                    false
            );
            return Command.SINGLE_SUCCESS;
        }

        players.sort(Comparator.comparing(
                EventOnPcSavedData.ProtectedPlayer::name,
                String.CASE_INSENSITIVE_ORDER
        ));

        StringBuilder message = new StringBuilder()
                .append("Jugadores con campo de fuerza (")
                .append(players.size())
                .append("):");

        for (EventOnPcSavedData.ProtectedPlayer entry : players) {
            boolean online = context.getSource().getServer()
                    .getPlayerList().getPlayer(entry.id()) != null;
            message.append("\n- ")
                    .append(entry.name())
                    .append(online ? " (conectado)" : " (desconectado)");
        }

        context.getSource().sendSuccess(
                () -> Component.literal(message.toString()),
                false
        );
        return Command.SINGLE_SUCCESS;
    }
}
