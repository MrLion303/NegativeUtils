package com.negative.negativeutils;

import java.util.Collection;
import java.util.List;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Controla la visibilidad del minimapa de Xaero sin una dependencia obligatoria.
 *
 * Si Xaero registra su efecto no_minimap en el servidor, se utiliza ese efecto.
 * En caso contrario se envían los códigos de control que Xaero reconoce en
 * mensajes del servidor. El código de restauración de Xaero restablece todos
 * sus indicadores de mensajes de sistema, no solamente el del minimapa.
 */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class XaeroMinimapCommands {
    private static final ResourceLocation NO_MINIMAP_ID =
            new ResourceLocation("xaerominimap", "no_minimap");

    private static final String DISABLE_CODE =
            "\u00a7n\u00a7o\u00a7m\u00a7i\u00a7n\u00a7i\u00a7m\u00a7a\u00a7p";
    private static final String RESET_CODE =
            "\u00a7r\u00a7e\u00a7s\u00a7e\u00a7t\u00a7x\u00a7a\u00a7e\u00a7r\u00a7o";

    private XaeroMinimapCommands() {
    }

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("negativeutils")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("minimap")
                        .then(Commands.literal("disable")
                                .executes(context -> setForSender(context, false))
                                .then(Commands.argument("jugadores", EntityArgument.players())
                                        .executes(context -> setForTargets(
                                                context,
                                                EntityArgument.getPlayers(context, "jugadores"),
                                                false
                                        ))))
                        .then(Commands.literal("enable")
                                .executes(context -> setForSender(context, true))
                                .then(Commands.argument("jugadores", EntityArgument.players())
                                        .executes(context -> setForTargets(
                                                context,
                                                EntityArgument.getPlayers(context, "jugadores"),
                                                true
                                        ))))));
    }

    private static int setForSender(
            CommandContext<CommandSourceStack> context,
            boolean enabled
    ) throws CommandSyntaxException {
        return setForTargets(
                context,
                List.of(context.getSource().getPlayerOrException()),
                enabled
        );
    }

    private static int setForTargets(
            CommandContext<CommandSourceStack> context,
            Collection<ServerPlayer> players,
            boolean enabled
    ) {
        if (players.isEmpty()) {
            context.getSource().sendFailure(Component.literal(
                    "No se encontraron jugadores para cambiar el minimapa."
            ));
            return 0;
        }

        MobEffect noMinimap = BuiltInRegistries.MOB_EFFECT
                .getOptional(NO_MINIMAP_ID)
                .orElse(null);

        for (ServerPlayer player : players) {
            if (noMinimap != null) {
                if (enabled) {
                    player.removeEffect(noMinimap);
                } else {
                    player.addEffect(new MobEffectInstance(
                            noMinimap,
                            -1,
                            0,
                            true,
                            false,
                            false
                    ));
                }
            } else {
                // Xaero reconoce estos códigos especiales en mensajes del servidor.
                // RESET_CODE restaura todos los indicadores de mensajes de sistema.
                player.sendSystemMessage(Component.literal(
                        enabled ? RESET_CODE : DISABLE_CODE
                ));
            }
        }

        String action = enabled
                ? "Minimapa de Xaero habilitado para "
                : "Minimapa de Xaero deshabilitado para ";
        String message = action + players.size()
                + (players.size() == 1 ? " jugador." : " jugadores.");
        context.getSource().sendSuccess(() -> Component.literal(message), true);
        return Command.SINGLE_SUCCESS;
    }
}
