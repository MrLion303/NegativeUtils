package com.negative.negativeutils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;

/** Guarda los jugadores que cuentan con el campo de fuerza de EventOnPC. */
public final class EventOnPcSavedData extends SavedData {
    private static final String DATA_NAME = "negativeutils_eventonpc";
    private static final String PLAYERS_TAG = "Players";
    private static final String FIELD_RADIUS_TAG = "FieldRadius";

    public static final double DEFAULT_FIELD_RADIUS = 2.0D;
    public static final double MIN_FIELD_RADIUS = 0.1D;
    public static final double MAX_FIELD_RADIUS = 64.0D;

    private final Map<UUID, String> protectedPlayers = new HashMap<>();
    private double fieldRadius = DEFAULT_FIELD_RADIUS;

    public static EventOnPcSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                EventOnPcSavedData::load,
                EventOnPcSavedData::new,
                DATA_NAME
        );
    }

    public static EventOnPcSavedData load(CompoundTag tag) {
        EventOnPcSavedData data = new EventOnPcSavedData();
        if (tag.contains(FIELD_RADIUS_TAG, Tag.TAG_DOUBLE)) {
            double savedRadius = tag.getDouble(FIELD_RADIUS_TAG);
            if (Double.isFinite(savedRadius)
                    && savedRadius >= MIN_FIELD_RADIUS
                    && savedRadius <= MAX_FIELD_RADIUS) {
                data.fieldRadius = savedRadius;
            }
        }

        ListTag players = tag.getList(PLAYERS_TAG, Tag.TAG_COMPOUND);

        for (int i = 0; i < players.size(); i++) {
            CompoundTag entry = players.getCompound(i);
            if (!entry.hasUUID("Player")) {
                continue;
            }

            UUID playerId = entry.getUUID("Player");
            String name = entry.getString("Name");
            if (name.isBlank()) {
                name = playerId.toString().substring(0, 8);
            }
            data.protectedPlayers.put(playerId, name);
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag players = new ListTag();

        for (Map.Entry<UUID, String> entry : protectedPlayers.entrySet()) {
            CompoundTag player = new CompoundTag();
            player.putUUID("Player", entry.getKey());
            player.putString("Name", entry.getValue());
            players.add(player);
        }

        tag.put(PLAYERS_TAG, players);
        tag.putDouble(FIELD_RADIUS_TAG, fieldRadius);
        return tag;
    }

    /** Añade o actualiza el nombre guardado de un jugador. */
    public boolean add(ServerPlayer player) {
        UUID playerId = player.getUUID();
        String currentName = player.getGameProfile().getName();
        String previousName = protectedPlayers.put(playerId, currentName);

        if (previousName == null || !previousName.equals(currentName)) {
            setDirty();
        }

        return previousName == null;
    }

    public boolean remove(UUID playerId) {
        boolean removed = protectedPlayers.remove(playerId) != null;
        if (removed) {
            setDirty();
        }
        return removed;
    }

    public double getFieldRadius() {
        return fieldRadius;
    }

    public void setFieldRadius(double radius) {
        if (!Double.isFinite(radius)
                || radius < MIN_FIELD_RADIUS
                || radius > MAX_FIELD_RADIUS) {
            throw new IllegalArgumentException("El radio debe estar entre "
                    + MIN_FIELD_RADIUS + " y " + MAX_FIELD_RADIUS + " bloques.");
        }

        if (Double.compare(fieldRadius, radius) != 0) {
            fieldRadius = radius;
            setDirty();
        }
    }

    public void resetFieldRadius() {
        setFieldRadius(DEFAULT_FIELD_RADIUS);
    }

    public boolean contains(UUID playerId) {
        return protectedPlayers.containsKey(playerId);
    }

    public Set<UUID> getPlayerIds() {
        return Set.copyOf(protectedPlayers.keySet());
    }

    public List<ProtectedPlayer> getPlayers() {
        List<ProtectedPlayer> result = new ArrayList<>();
        protectedPlayers.forEach((id, name) -> result.add(new ProtectedPlayer(id, name)));
        return List.copyOf(result);
    }

    public record ProtectedPlayer(UUID id, String name) {
    }
}
