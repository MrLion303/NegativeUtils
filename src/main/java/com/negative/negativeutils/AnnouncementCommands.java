package com.negative.negativeutils;

import com.mojang.brigadier.Command;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = NegativeUtilsMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AnnouncementCommands {
    private AnnouncementCommands() {}

    @SubscribeEvent
    public static void registerCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("negativeutils")
                        .then(Commands.literal("anuncios")
                                .then(Commands.literal("admin")
                                        .requires(source -> source.hasPermission(2)
                                                && source.getEntity() instanceof ServerPlayer)
                                        .executes(context -> {
                                            ServerPlayer player = context.getSource().getPlayerOrException();
                                            AnnouncementNetwork.openAdminMenu(player);
                                            context.getSource().sendSuccess(
                                                    () -> Component.literal("Abriendo administración de anuncios."),
                                                    false);
                                            return Command.SINGLE_SUCCESS;
                                        }))
                        )
        );
    }
}
