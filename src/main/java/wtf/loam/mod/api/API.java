package wtf.loam.mod.api;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.uuid.Uuid;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.StringSerializer;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JvmStreamsKt;
import org.apache.http.client.utils.URIBuilder;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.util.BuildInfoLoader;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.RenderResult;
import wtf.loam.mod.util.TemplateRenderer;

/** Requests to the Hypixel, Mojang, Cubelify, OptiFine and Loam web services. */
public final class API {
    public static final API INSTANCE = new API();
    private static final String USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/144.0.0.0 Safari/537.36 LoamMod/v"
        + BuildInfoLoader.getBuildInfo().getVersion();
    private static final Json json = JsonKt.Json(Json.Default, builder -> {
        builder.setIgnoreUnknownKeys(true);
        builder.setCoerceInputValues(true);
        return Unit.INSTANCE;
    });
    private static final Regex COLOR_CODE_REGEX = new Regex("&([0-9a-fk-orA-FK-OR])");

    private API() {
    }

    private final HttpURLConnection openConnection(URL url) {
        try {
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setUseCaches(true);
            connection.setReadTimeout(15000);
            connection.setConnectTimeout(15000);
            connection.addRequestProperty("User-Agent", USER_AGENT);
            if (StringsKt.endsWith(url.getHost(), ".hypixel.net", false)
                && LoamMod.INSTANCE.isInitialized()
                && !StringsKt.isBlank(LoamMod.INSTANCE.getConfig().getHypixelApiKey())) {
                connection.setRequestProperty("API-Key", LoamMod.INSTANCE.getConfig().getHypixelApiKey());
            }

            return connection;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    private final HttpURLConnection openGetRequest(String url, List<Pair<String, String>> headers) {
        try {
            HttpURLConnection connection = this.openConnection(new URL(url));

            for (Pair<String, String> header : headers) {
                connection.addRequestProperty(header.getFirst(), header.getSecond());
            }

            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestMethod("GET");
            return connection;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    static HttpURLConnection openGetRequestWithDefaults(API api, String url, List<Pair<String, String>> headers, int mask, Object marker) {
        if ((mask & 2) != 0) {
            headers = CollectionsKt.emptyList();
        }

        return api.openGetRequest(url, headers);
    }

    public final GuildData fetchGuild(UUID uuid) {
        try {
            if (StringsKt.isBlank(LoamMod.INSTANCE.getConfig().getHypixelApiKey())) {
                throw new IllegalStateException("Missing Hypixel API key".toString());
            }

            HttpURLConnection connection = openGetRequestWithDefaults(this, "https://api.hypixel.net/v2/guild?player=" + uuid, null, 2, null);
            InputStream inputStream = connection.getInputStream();
            Throwable throwable = null;

            GuildResponse response;
            try {
                json.getSerializersModule();
                response = JvmStreamsKt.decodeFromStream(json, GuildResponse.Companion.serializer(), inputStream);
            } catch (Throwable exception) {
                throwable = exception;
                throw exception;
            } finally {
                CloseableKt.closeFinally(inputStream, throwable);
            }

            return response.getGuild();
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public final HypixelData fetchHypixelData(UUID uuid) {
        try {
            if (StringsKt.isBlank(LoamMod.INSTANCE.getConfig().getHypixelApiKey())) {
                throw new IllegalStateException("Missing Hypixel API key".toString());
            }

            HttpURLConnection connection = openGetRequestWithDefaults(this, "https://api.hypixel.net/v2/player?uuid=" + uuid, null, 2, null);
            InputStream inputStream = connection.getInputStream();
            Throwable throwable = null;

            JsonObject response;
            try {
                json.getSerializersModule();
                response = JvmStreamsKt.decodeFromStream(json, JsonObject.Companion.serializer(), inputStream);
            } catch (Throwable exception) {
                throwable = exception;
                throw exception;
            } finally {
                CloseableKt.closeFinally(inputStream, throwable);
            }

            Object playerElement = response.get((Object)"player");
            JsonObject player = playerElement instanceof JsonObject ? (JsonObject)playerElement : null;
            return new HypixelData(player == null ? new JsonObject(MapsKt.emptyMap()) : player);
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public final List<CubelifyTag> fetchCubelifyTags(String url, String name, UUID id) {
        try {
            String source = LoamMod.INSTANCE.getGameDetector().getServerType() == null ? "MANUAL" : "GAME";
            Map<String, Object> parameters = MapsKt.mapOf(TuplesKt.to("name", name), TuplesKt.to("id", id.toString()), TuplesKt.to("sources", source));
            RenderResult renderResult = TemplateRenderer.INSTANCE.render(url, parameters);
            String renderedUrl = renderResult.component1();
            Set<String> usedKeys = renderResult.component2();
            URIBuilder uriBuilder = new URIBuilder(renderedUrl);

            for (Entry<String, Object> entry : parameters.entrySet()) {
                String key = entry.getKey();
                String value = (String)entry.getValue();
                if (!usedKeys.contains(key)) {
                    uriBuilder.setParameter(key, value);
                }
            }

            HttpURLConnection connection = openGetRequestWithDefaults(this, uriBuilder.build().toString(), null, 2, null);
            InputStream inputStream = connection.getInputStream();
            Throwable throwable = null;

            CubelifyResponse response;
            try {
                json.getSerializersModule();
                response = JvmStreamsKt.decodeFromStream(json, CubelifyResponse.Companion.serializer(), inputStream);
            } catch (Throwable exception) {
                throwable = exception;
                throw exception;
            } finally {
                CloseableKt.closeFinally(inputStream, throwable);
            }

            List<CubelifyTag> tags = response.getTags();
            return tags == null ? CollectionsKt.emptyList() : tags;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public final Pair<String, UUID> fetchUuid(String nameOrId) {
        try {
            HttpURLConnection connection = openGetRequestWithDefaults(
                this,
                nameOrId.length() > 16
                    ? "https://sessionserver.mojang.com/session/minecraft/profile/" + StringsKt.replace(nameOrId, "-", "", false)
                    : "https://api.mojang.com/users/profiles/minecraft/" + nameOrId,
                null,
                2,
                null
            );
            switch (connection.getResponseCode()) {
                case 204:
                case 400:
                case 404:
                    return null;
                default:
                    InputStream inputStream = connection.getInputStream();
                    Throwable throwable = null;

                    MojangResponse response;
                    try {
                        json.getSerializersModule();
                        response = JvmStreamsKt.decodeFromStream(json, MojangResponse.Companion.serializer(), inputStream);
                    } catch (Throwable exception) {
                        throwable = exception;
                        throw exception;
                    } finally {
                        CloseableKt.closeFinally(inputStream, throwable);
                    }

                    String name = response.getName();
                    Uuid uuid = response.getId();
                    long leastSignificantBits = uuid.getLeastSignificantBits();
                    long mostSignificantBits = uuid.getMostSignificantBits();
                    return TuplesKt.to(name, new UUID(mostSignificantBits, leastSignificantBits));
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public final Map<UUID, String> fetchRanks() {
        try {
            HttpURLConnection connection = openGetRequestWithDefaults(this, "https://api.loam.wtf/ranks", null, 2, null);
            InputStream inputStream = connection.getInputStream();
            Throwable throwable = null;

            Map<String, ? extends String> ranks;
            try {
                json.getSerializersModule();
                ranks = JvmStreamsKt.decodeFromStream(
                    json,
                    new LinkedHashMapSerializer<>(StringSerializer.INSTANCE, StringSerializer.INSTANCE),
                    inputStream
                );
            } catch (Throwable exception) {
                throwable = exception;
                throw exception;
            } finally {
                CloseableKt.closeFinally(inputStream, throwable);
            }

            Set<? extends Entry<String, ? extends String>> entries = ranks.entrySet();
            List<Pair<UUID, String>> ranksByUuid = new ArrayList<>();

            for (Entry<String, ? extends String> entry : entries) {
                String key = entry.getKey();
                String rank = entry.getValue();

                Object parsedId;
                try {
                    parsedId = UUID.fromString(key);
                } catch (Throwable exception) {
                    parsedId = ResultKt.createFailure(exception);
                }

                UUID uuid = (UUID)(KotlinCompat.isFailure(parsedId) ? null : parsedId);
                Pair<UUID, String> uuidAndRank = uuid == null ? null : TuplesKt.to(uuid, COLOR_CODE_REGEX.replace(rank, "§$1"));
                if (uuidAndRank != null) {
                    ranksByUuid.add(uuidAndRank);
                }
            }

            return MapsKt.toMap(ranksByUuid);
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public final boolean hasOptifineCape(String name) {
        try {
            HttpURLConnection connection = openGetRequestWithDefaults(this, "http://s.optifine.net/capes/" + name + ".png", null, 2, null);
            return connection.getResponseCode() == 200;
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    public static final HttpURLConnection openConnectionAccessor(API api, URL url) {
        return api.openConnection(url);
    }

    public static final String getUserAgent() {
        return USER_AGENT;
    }

    public static final Json getJson() {
        return json;
    }
}
