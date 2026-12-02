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

    private final Map<UUID, String> protectedPlayers = new HashMap<>();

    public static EventOnPcSavedData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(
                EventOnPcSavedData::load,
                EventOnPcSavedData::new,
                DATA_NAME
        );
    }

    public static EventOnPcSavedData load(CompoundTag tag) {
        EventOnPcSavedData data = new EventOnPcSavedData();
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
