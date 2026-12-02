package com.negative.negativeutils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Aplica el empuje del campo de fuerza de EventOnPC en el servidor. */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class EventOnPcFieldEvents {
    private static final double FIELD_RADIUS = 2.0D;
    private static final double FIELD_RADIUS_SQR = FIELD_RADIUS * FIELD_RADIUS;
    private static final double MAX_VERTICAL_DIFFERENCE = 2.5D;

    private EventOnPcFieldEvents() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        List<ServerPlayer> onlinePlayers = event.getServer().getPlayerList().getPlayers();
        if (onlinePlayers.size() < 2) {
            return;
        }

        EventOnPcSavedData data = EventOnPcSavedData.get(event.getServer());
        Set<UUID> protectedIds = data.getPlayerIds();
        if (protectedIds.isEmpty()) {
            return;
        }

        for (ServerPlayer intruder : onlinePlayers) {
            if (!intruder.isAlive() || intruder.isSpectator() || protectedIds.contains(intruder.getUUID())) {
                continue;
            }

            ServerPlayer nearestProtected = null;
            double nearestDistanceSqr = FIELD_RADIUS_SQR;

            for (ServerPlayer protectedPlayer : onlinePlayers) {
                if (!protectedIds.contains(protectedPlayer.getUUID())
                        || !protectedPlayer.isAlive()
                        || protectedPlayer.isSpectator()
                        || protectedPlayer.level() != intruder.level()) {
                    continue;
                }

                double verticalDifference = Math.abs(intruder.getY() - protectedPlayer.getY());
                if (verticalDifference > MAX_VERTICAL_DIFFERENCE) {
                    continue;
                }

                double dx = intruder.getX() - protectedPlayer.getX();
                double dz = intruder.getZ() - protectedPlayer.getZ();
                double distanceSqr = dx * dx + dz * dz;

                if (distanceSqr < nearestDistanceSqr) {
                    nearestDistanceSqr = distanceSqr;
                    nearestProtected = protectedPlayer;
                }
            }

            if (nearestProtected != null) {
                repel(intruder, nearestProtected, nearestDistanceSqr);
            }
        }
    }

    private static void repel(
            ServerPlayer intruder,
            ServerPlayer protectedPlayer,
            double distanceSqr
    ) {
        double dx = intruder.getX() - protectedPlayer.getX();
        double dz = intruder.getZ() - protectedPlayer.getZ();
        double distance = Math.sqrt(distanceSqr);

        if (distance < 0.0001D) {
            // Evita una dirección indefinida si ambos jugadores ocupan el mismo punto.
            double angle = ((intruder.getUUID().getLeastSignificantBits() & 0xFFFFL) / 65535.0D)
                    * Math.PI * 2.0D;
            dx = Math.cos(angle);
            dz = Math.sin(angle);
            distance = 1.0D;
        }

        double directionX = dx / distance;
        double directionZ = dz / distance;

        // Elimina únicamente la velocidad radial que llevaría al jugador hacia el protegido.
        Vec3 velocity = intruder.getDeltaMovement();
        double inwardSpeed = velocity.x * directionX + velocity.z * directionZ;
        if (inwardSpeed < 0.0D) {
            intruder.setDeltaMovement(
                    velocity.x - directionX * inwardSpeed,
                    velocity.y,
                    velocity.z - directionZ * inwardSpeed
            );
        }

        // El empuje aumenta ligeramente cuanto más se interna en el campo.
        double proximity = 1.0D - Math.min(distance / FIELD_RADIUS, 1.0D);
        double impulse = 0.025D + proximity * 0.025D;
        intruder.push(directionX * impulse, 0.0D, directionZ * impulse);
    }
}
