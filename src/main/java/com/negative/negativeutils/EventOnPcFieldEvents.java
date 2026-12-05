package com.negative.negativeutils;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mantiene el límite del campo de fuerza de EventOnPC en el servidor. */
@Mod.EventBusSubscriber(
        modid = NegativeUtilsMod.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.FORGE
)
public final class EventOnPcFieldEvents {
    private static final double FIELD_BOUNDARY_PADDING = 0.03D;
    private static final double MAX_VERTICAL_DIFFERENCE = 2.5D;
    private static final double MIN_OUTWARD_SPEED = 0.065D;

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

        double fieldRadius = data.getFieldRadius();
        double fieldRadiusSqr = fieldRadius * fieldRadius;

        for (ServerPlayer intruder : onlinePlayers) {
            if (!intruder.isAlive() || intruder.isSpectator()
                    || intruder.isPassenger()
                    || protectedIds.contains(intruder.getUUID())) {
                continue;
            }

            ServerPlayer nearestProtected = null;
            double nearestDistanceSqr = fieldRadiusSqr;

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
                repel(intruder, nearestProtected, nearestDistanceSqr, fieldRadius);
            }
        }
    }

    private static void repel(
            ServerPlayer intruder,
            ServerPlayer protectedPlayer,
            double distanceSqr,
            double fieldRadius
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

        /*
         * El servidor corrige la posición si el jugador ya cruzó el límite.
         * Se deja un pequeño margen para evitar que quede justo en el borde
         * y vuelva a entrar por redondeos o movimiento del cliente.
         */
        double correctedDistance = fieldRadius + FIELD_BOUNDARY_PADDING;
        double correctedX = protectedPlayer.getX() + directionX * correctedDistance;
        double correctedZ = protectedPlayer.getZ() + directionZ * correctedDistance;

        intruder.connection.teleport(
                correctedX,
                intruder.getY(),
                correctedZ,
                intruder.getYRot(),
                intruder.getXRot()
        );

        // Conserva el movimiento lateral y vertical, pero elimina la entrada
        // hacia el jugador protegido y aplica un retroceso pequeño y perceptible.
        Vec3 velocity = intruder.getDeltaMovement();
        double radialSpeed = velocity.x * directionX + velocity.z * directionZ;
        if (radialSpeed < MIN_OUTWARD_SPEED) {
            double correction = MIN_OUTWARD_SPEED - radialSpeed;
            intruder.setDeltaMovement(
                    velocity.x + directionX * correction,
                    velocity.y,
                    velocity.z + directionZ * correction
            );
        }
    }
}
