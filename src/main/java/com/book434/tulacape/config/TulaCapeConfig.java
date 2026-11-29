package com.book434.tulacape.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

// reads/writes config/tulacape.json and the local member cache
public final class TulaCapeConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("TulaCape");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static final String DEFAULT_LIST_URL =
            "https://raw.githubusercontent.com/NotBook434/TulaCape/main/members.json";

    public boolean enabled = true;
    public String listUrl = DEFAULT_LIST_URL;
    public int refreshMinutes = 5;
    public boolean overrideExistingCape = true;

    private static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve("tulacape.json");
    }

    private static Path cachePath() {
        return FabricLoader.getInstance().getConfigDir().resolve("tulacape-cache.json");
    }

    public static TulaCapeConfig load() {
        Path path = configPath();
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                TulaCapeConfig loaded = GSON.fromJson(json, TulaCapeConfig.class);
                if (loaded != null) {
                    loaded.sanitize();
                    return loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read TulaCape config, using defaults", e);
            }
        }

        TulaCapeConfig defaults = new TulaCapeConfig();
        defaults.save();
        return defaults;
    }

    public void save() {
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Failed to save TulaCape config", e);
        }
    }

    public boolean hasConfiguredRemoteUrl() {
        if (listUrl == null || listUrl.isBlank()) {
            return false;
        }
        if (listUrl.contains("TU_USUARIO")) {
            return false;
        }
        return listUrl.startsWith("https://") || listUrl.startsWith("http://");
    }

    public static List<String> loadCachedMembers() {
        Path path = cachePath();
        if (!Files.exists(path)) {
            return List.of();
        }
        try {
            String raw = Files.readString(path, StandardCharsets.UTF_8);
            JsonElement root = JsonParser.parseString(raw);
            if (!root.isJsonArray()) {
                return List.of();
            }
            List<String> names = new ArrayList<>();
            for (JsonElement el : root.getAsJsonArray()) {
                if (el.isJsonPrimitive()) {
                    String value = el.getAsString().trim();
                    if (!value.isEmpty()) {
                        names.add(value);
                    }
                }
            }
            return names;
        } catch (Exception e) {
            LOGGER.warn("Failed to read TulaCape member cache", e);
            return List.of();
        }
    }

    public static void saveCachedMembers(Collection<String> members) {
        Path path = cachePath();
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(members), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Failed to save TulaCape member cache", e);
        }
    }

    private void sanitize() {
        // swap out old placeholder URLs if an older config is still on disk
        if (listUrl == null || listUrl.isBlank() || listUrl.contains("TU_USUARIO")) {
            listUrl = DEFAULT_LIST_URL;
        }
        // clamp refresh interval so we don't accidentally spam GitHub
        if (refreshMinutes < 1) {
            refreshMinutes = 1;
        }
    }
}