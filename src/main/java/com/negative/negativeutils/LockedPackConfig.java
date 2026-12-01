package com.negative.negativeutils;

import com.mojang.logging.LogUtils;
import net.minecraft.server.packs.repository.Pack;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class LockedPackConfig {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Path CONFIG_FILE = FMLPaths.CONFIGDIR.get().resolve("negativeutils-locked-packs.txt");
    private static final String DEFAULT_CONTENT = """
            # Paquetes de recursos que quedan bloqueados mientras estan activos.
            # Escribe un nombre de archivo .zip por linea.
            # El orden establece la prioridad: el primer paquete queda mas arriba.
            # Un paquete no se activa automaticamente por aparecer aqui.
            #
            # Ejemplo:
            # overland.zip
            # negative_studios.zip
            """;

    private static volatile Map<String, Integer> priorities = Collections.emptyMap();

    private LockedPackConfig() {
    }

    public static void initialize() {
        reload();
    }

    public static void reload() {
        try {
            Files.createDirectories(CONFIG_FILE.getParent());
            if (Files.notExists(CONFIG_FILE)) {
                Files.writeString(
                        CONFIG_FILE,
                        DEFAULT_CONTENT,
                        StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE_NEW
                );
            }

            Map<String, Integer> loaded = new LinkedHashMap<>();
            for (String line : Files.readAllLines(CONFIG_FILE, StandardCharsets.UTF_8)) {
                String fileName = line.trim();
                if (fileName.isEmpty() || fileName.startsWith("#")) {
                    continue;
                }

                fileName = fileName.replace('\\', '/');
                int separator = fileName.lastIndexOf('/');
                if (separator >= 0) {
                    fileName = fileName.substring(separator + 1);
                }

                if (!fileName.toLowerCase(Locale.ROOT).endsWith(".zip")) {
                    continue;
                }

                loaded.putIfAbsent(fileName.toLowerCase(Locale.ROOT), loaded.size());
            }

            priorities = Collections.unmodifiableMap(loaded);
        } catch (IOException exception) {
            priorities = Collections.emptyMap();
            LOGGER.warn("No se pudo leer la lista de paquetes bloqueados de NegativeUtils.", exception);
        }
    }

    public static boolean isConfigured(String packId) {
        return getPriority(packId) != Integer.MAX_VALUE;
    }

    public static void sortSelected(List<Pack> selectedPacks) {
        if (priorities.isEmpty() || selectedPacks.size() < 2) {
            return;
        }

        selectedPacks.sort(Comparator.comparingInt(pack -> getPriority(pack.getId())));
    }

    private static int getPriority(String packId) {
        if (packId == null || packId.isBlank()) {
            return Integer.MAX_VALUE;
        }

        String fileName = packId.replace('\\', '/');
        int separator = fileName.lastIndexOf('/');
        if (separator >= 0) {
            fileName = fileName.substring(separator + 1);
        }

        return priorities.getOrDefault(fileName.toLowerCase(Locale.ROOT), Integer.MAX_VALUE);
    }
}
