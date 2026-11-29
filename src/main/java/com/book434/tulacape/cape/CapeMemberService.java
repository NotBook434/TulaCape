package com.book434.tulacape.cape;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.book434.tulacape.config.TulaCapeConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

// grabs the clan list from GitHub and keeps an offline disk cache
public final class CapeMemberService {
    private static final Logger LOGGER = LoggerFactory.getLogger("TulaCape");

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private static final Set<String> ACTIVE_MEMBERS = ConcurrentHashMap.newKeySet();

    private static volatile TulaCapeConfig config = new TulaCapeConfig();
    private static volatile boolean initialized = false;
    private static volatile boolean fetchInFlight = false;

    private CapeMemberService() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }
        initialized = true;

        config = TulaCapeConfig.load();
        seedInitialMembers();

        if (!config.hasConfiguredRemoteUrl()) {
            LOGGER.info("TulaCape remote listUrl is not configured yet; using local cache only.");
            return;
        }

        ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "TulaCape-MemberSync");
            thread.setDaemon(true);
            return thread;
        });

        scheduler.scheduleAtFixedRate(
                CapeMemberService::refreshAsync,
                0L,
                config.refreshMinutes,
                TimeUnit.MINUTES
        );
    }

    public static boolean isEnabled() {
        return config.enabled;
    }

    public static boolean shouldOverrideExistingCape() {
        return config.overrideExistingCape;
    }

    public static boolean isMember(String username) {
        if (!config.enabled || username == null || username.isBlank()) {
            return false;
        }
        return ACTIVE_MEMBERS.contains(username.trim().toLowerCase(Locale.ROOT));
    }

    private static void seedInitialMembers() {
        // load cached names right away so capes show up before the HTTP call finishes
        List<String> cached = TulaCapeConfig.loadCachedMembers();
        if (!cached.isEmpty()) {
            replaceMembers(cached);
        }
    }

    private static void refreshAsync() {
        if (fetchInFlight || !config.enabled || !config.hasConfiguredRemoteUrl()) {
            return;
        }
        fetchInFlight = true;

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(config.listUrl))
                    .timeout(Duration.ofSeconds(8))
                    .header("Accept", "application/json")
                    .header("User-Agent", "TulaCape-FabricMod")
                    .GET()
                    .build();

            HTTP_CLIENT.sendAsync(request, HttpResponse.BodyHandlers.ofString())
                    .thenAccept(response -> {
                        if (response.statusCode() == 200) {
                            Set<String> parsed = parseMembersJson(response.body());
                            if (!parsed.isEmpty()) {
                                replaceMembers(parsed);
                                TulaCapeConfig.saveCachedMembers(parsed);
                                LOGGER.info("Synced {} tulagrande cape members.", parsed.size());
                            }
                        } else {
                            LOGGER.warn("TulaCape remote list returned HTTP {}", response.statusCode());
                        }
                    })
                    .exceptionally(ex -> {
                        LOGGER.warn("Could not sync TulaCape member list: {}", ex.getMessage());
                        return null;
                    })
                    .whenComplete((ignored, throwable) -> fetchInFlight = false);
        } catch (Exception e) {
            fetchInFlight = false;
            LOGGER.warn("Invalid TulaCape listUrl '{}': {}", config.listUrl, e.getMessage());
        }
    }

    static Set<String> parseMembersJson(String body) {
        Set<String> parsed = ConcurrentHashMap.newKeySet();
        if (body == null || body.isBlank()) {
            return parsed;
        }

        // accepts { "members": [...] } or just a plain array [...]
        JsonElement root = JsonParser.parseString(body);
        JsonArray array = null;
        if (root.isJsonArray()) {
            array = root.getAsJsonArray();
        } else if (root.isJsonObject()) {
            JsonObject obj = root.getAsJsonObject();
            if (obj.has("members") && obj.get("members").isJsonArray()) {
                array = obj.getAsJsonArray("members");
            }
        }

        if (array == null) {
            return parsed;
        }

        for (JsonElement element : array) {
            if (element.isJsonPrimitive()) {
                String name = element.getAsString().trim().toLowerCase(Locale.ROOT);
                if (!name.isEmpty()) {
                    parsed.add(name);
                }
            }
        }
        return parsed;
    }

    private static void replaceMembers(Iterable<String> names) {
        Set<String> normalized = ConcurrentHashMap.newKeySet();
        for (String name : names) {
            if (name != null) {
                String clean = name.trim().toLowerCase(Locale.ROOT);
                if (!clean.isEmpty()) {
                    normalized.add(clean);
                }
            }
        }
        ACTIVE_MEMBERS.clear();
        ACTIVE_MEMBERS.addAll(normalized);
        // wipe the skin cache so changes apply on the next frame
        CapeTextureHelper.clearCache();
    }
}