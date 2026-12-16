package com.negative.negativeutils;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.tree.CommandNode;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Map;

/**
 * Compatibilidad opcional con Subtitle Mod.
 *
 * Conserva el selector vanilla de /subtitle y corrige el envío de CatoAPI:
 * ForgeNetworkPlatform.sendToAllPlayers ignora la lista recibida y usa
 * PacketDistributor.ALL. Aquí enviamos el paquete por separado a cada jugador
 * seleccionado mediante CatoNetwork.sendToPlayer.
 */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class SubtitleModIntegration {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String SUBTITLE_PACKET_CLASS =
            "me.katto.subtitlemod.SubtitlePacket";
    private static final String CATO_NETWORK_CLASS =
            "me.katto.catoapi.network.CatoNetwork";

    private SubtitleModIntegration() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void registerSubtitleCommand(RegisterCommandsEvent event) {
        if (!ModList.get().isLoaded("subtitlemod")) {
            return;
        }

        // Si Subtitle Mod ya registró el comando, quitamos su argumento
        // original antes de volver a registrar la misma ruta con EntityArgument.
        var existingCommand = event.getDispatcher().getRoot().getChild("subtitle");
        if (existingCommand != null
                && existingCommand.getChild("players") != null
                && !removeArgumentNode(existingCommand, "players")) {
            return;
        }

        event.getDispatcher().register(
                Commands.literal("subtitle")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.argument("players", EntityArgument.players())
                                        .then(
                                                Commands.argument("seconds", IntegerArgumentType.integer())
                                                        .then(
                                                                Commands.argument("message", StringArgumentType.greedyString())
                                                                        .executes(SubtitleModIntegration::sendSubtitle)
                                                        )
                                        )
                        )
        );
    }

    /**
     * Brigadier no expone una operación pública para retirar argumentos.
     * Se elimina el nodo de sus índices internos antes de registrar el argumento vanilla.
     */
    private static boolean removeArgumentNode(CommandNode<?> parent, String name) {
        try {
            for (String fieldName : new String[]{"children", "arguments"}) {
                Field field = CommandNode.class.getDeclaredField(fieldName);
                field.setAccessible(true);
                Object value = field.get(parent);
                if (value instanceof Map<?, ?> nodes) {
                    nodes.remove(name);
                }
            }
            return true;
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.error("No se pudo reemplazar el selector de /subtitle de Subtitle Mod.", exception);
            return false;
        }
    }

    private static int sendSubtitle(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> players = EntityArgument.getPlayers(context, "players");
        int seconds = IntegerArgumentType.getInteger(context, "seconds");
        String message = StringArgumentType.getString(context, "message");

        if (!sendSubtitlePacket(players, seconds, message)) {
            context.getSource().sendFailure(
                    Component.literal("NegativeUtils no pudo comunicarse con Subtitle Mod. Revisa que Subtitle Mod y CatoAPI estén instalados correctamente.")
            );
            return 0;
        }

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Subtítulo enviado a " + players.size() + " jugador(es) por " + seconds + " segundo(s)."
                ),
                false
        );

        return Command.SINGLE_SUCCESS;
    }

    /**
     * Usa el paquete registrado por Subtitle Mod, pero envía a cada destinatario
     * mediante sendToPlayer. En esta versión de CatoAPI, sendToAllPlayers ignora
     * el Iterable recibido y distribuye a PacketDistributor.ALL.
     *
     * La reflexión mantiene Subtitle Mod y CatoAPI como dependencias opcionales
     * de NegativeUtils.
     */
    private static boolean sendSubtitlePacket(
            Collection<ServerPlayer> players,
            int seconds,
            String message
    ) {
        try {
            ClassLoader classLoader = SubtitleModIntegration.class.getClassLoader();

            Class<?> packetClass = Class.forName(
                    SUBTITLE_PACKET_CLASS,
                    true,
                    classLoader
            );
            Constructor<?> packetConstructor = packetClass.getConstructor(
                    int.class,
                    String.class
            );
            Object packet = packetConstructor.newInstance(seconds, message);

            Class<?> networkClass = Class.forName(
                    CATO_NETWORK_CLASS,
                    true,
                    classLoader
            );
            Method sendToPlayer = networkClass.getMethod(
                    "sendToPlayer",
                    ServerPlayer.class,
                    Object.class
            );

            for (ServerPlayer player : players) {
                sendToPlayer.invoke(null, player, packet);
            }
            return true;
        } catch (ReflectiveOperationException | LinkageError exception) {
            LOGGER.error("No se pudo enviar un subtítulo mediante Subtitle Mod.", exception);
            return false;
        }
    }
}
