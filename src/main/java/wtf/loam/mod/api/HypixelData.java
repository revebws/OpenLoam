package wtf.loam.mod.api;

import java.util.Arrays;
import java.util.Collection;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.jvm.internal.Reflection;
import kotlin.jvm.internal.markers.KMappedMarker;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;
import wtf.loam.mod.util.JsonUtil;
import wtf.loam.mod.util.RankFormatter;

/** Statistics of a player as returned by the Hypixel API; also a read-only view of the raw JSON object. */
public final class HypixelData implements Map<String, JsonElement>, KMappedMarker {
    static final KProperty<Object>[] delegatedProperties = new KProperty[]{
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "stars", "getStars()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "finalKills", "getFinalKills()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "finalDeaths", "getFinalDeaths()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "bedwarsWins", "getBedwarsWins()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "bedwarsLosses", "getBedwarsLosses()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "bedsBroken", "getBedsBroken()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "bedsLost", "getBedsLost()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsExp", "getSkywarsExp()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsWins", "getSkywarsWins()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsLosses", "getSkywarsLosses()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsKills", "getSkywarsKills()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsDeaths", "getSkywarsDeaths()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "skywarsWinstreak", "getSkywarsWinstreak()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "duelsWins", "getDuelsWins()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "duelsLosses", "getDuelsLosses()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "duelsKills", "getDuelsKills()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "duelsDeaths", "getDuelsDeaths()I", 0)),
        Reflection.property1(new PropertyReference1Impl(HypixelData.class, "duelsWinstreak", "getDuelsWinstreak()I", 0))
    };
    private final JsonObject player;
    private final Lazy<RankFormatter> rankFormatter$delegate;
    private final JsonPathDelegate stars$delegate;
    private final String activeStar;
    private final String activePrestigeScheme;
    private final String activePrestigeBracket;
    private final JsonPathDelegate finalKills$delegate;
    private final JsonPathDelegate finalDeaths$delegate;
    private final JsonPathDelegate bedwarsWins$delegate;
    private final JsonPathDelegate bedwarsLosses$delegate;
    private final JsonPathDelegate bedsBroken$delegate;
    private final JsonPathDelegate bedsLost$delegate;
    private final String formattedSkywarsLevel;
    private final JsonPathDelegate skywarsExp$delegate;
    private final long networkExp;
    private final int networkLevel;
    private final JsonPathDelegate skywarsWins$delegate;
    private final JsonPathDelegate skywarsLosses$delegate;
    private final JsonPathDelegate skywarsKills$delegate;
    private final JsonPathDelegate skywarsDeaths$delegate;
    private final JsonPathDelegate skywarsWinstreak$delegate;
    private final JsonPathDelegate duelsWins$delegate;
    private final JsonPathDelegate duelsLosses$delegate;
    private final JsonPathDelegate duelsKills$delegate;
    private final JsonPathDelegate duelsDeaths$delegate;
    private final JsonPathDelegate duelsWinstreak$delegate;

    public HypixelData(JsonObject player) {
        this.player = player;
        this.rankFormatter$delegate = LazyKt.lazy(() -> new RankFormatter(this.player));
        this.stars$delegate = this.intStat("achievements.bedwars_level", 1);
        JsonElement starElement = this.getByPath("stats.Bedwars.active_star");
        String star = starElement == null ? null : JsonUtil.stringOrNull(starElement);
        this.activeStar = star == null ? "" : star;
        JsonElement schemeElement = this.getByPath("stats.Bedwars.active_prestige_scheme");
        String scheme = schemeElement == null ? null : JsonUtil.stringOrNull(schemeElement);
        this.activePrestigeScheme = scheme == null ? "" : scheme;
        JsonElement bracketElement = this.getByPath("stats.Bedwars.active_prestige_bracket");
        String bracket = bracketElement == null ? null : JsonUtil.stringOrNull(bracketElement);
        this.activePrestigeBracket = bracket == null ? "" : bracket;
        this.finalKills$delegate = this.intStat("stats.Bedwars.final_kills_bedwars", 0);
        this.finalDeaths$delegate = this.intStat("stats.Bedwars.final_deaths_bedwars", 0);
        this.bedwarsWins$delegate = this.intStat("stats.Bedwars.wins_bedwars", 0);
        this.bedwarsLosses$delegate = this.intStat("stats.Bedwars.losses_bedwars", 0);
        this.bedsBroken$delegate = this.intStat("stats.Bedwars.beds_broken_bedwars", 0);
        this.bedsLost$delegate = this.intStat("stats.Bedwars.beds_lost_bedwars", 0);
        JsonElement levelElement = this.getByPath("stats.SkyWars.levelFormattedWithBrackets");
        String level = levelElement == null ? null : JsonUtil.stringOrNull(levelElement);
        String trimmedLevel = level == null ? null : StringsKt.removeSuffix(level, " ");
        this.formattedSkywarsLevel = trimmedLevel == null ? "§7[§71§7✯§7]§r" : trimmedLevel;
        this.skywarsExp$delegate = this.intStat("stats.SkyWars.skywars_experience", 0);
        Object expElement = this.player.get((Object)"networkExp");
        JsonPrimitive expPrimitive = expElement instanceof JsonPrimitive ? (JsonPrimitive)expElement : null;
        Long exp = expPrimitive == null ? null : JsonElementKt.getLongOrNull(expPrimitive);
        this.networkExp = exp == null ? 0L : exp;
        this.networkLevel = (int)(Math.sqrt((double)2 * this.networkExp + 30625) / 50 - 2.5);
        this.skywarsWins$delegate = this.intStat("stats.SkyWars.wins", 0);
        this.skywarsLosses$delegate = this.intStat("stats.SkyWars.losses", 0);
        this.skywarsKills$delegate = this.intStat("stats.SkyWars.kills", 0);
        this.skywarsDeaths$delegate = this.intStat("stats.SkyWars.deaths", 0);
        this.skywarsWinstreak$delegate = this.intStat("stats.SkyWars.winstreak", 0);
        this.duelsWins$delegate = this.intStat("stats.Duels.wins", 0);
        this.duelsLosses$delegate = this.intStat("stats.Duels.losses", 0);
        this.duelsKills$delegate = this.intStat("stats.Duels.kills", 0);
        this.duelsDeaths$delegate = this.intStat("stats.Duels.deaths", 0);
        this.duelsWinstreak$delegate = this.intStat("stats.Duels.current_winstreak", 0);
    }

    public final RankFormatter getRankFormatter() {
        return this.rankFormatter$delegate.getValue();
    }

    public final int getStars() {
        return this.stars$delegate.getValue(this, delegatedProperties[0]);
    }

    public final String getActiveStar() {
        return this.activeStar;
    }

    public final String getActivePrestigeScheme() {
        return this.activePrestigeScheme;
    }

    public final String getActivePrestigeBracket() {
        return this.activePrestigeBracket;
    }

    public final int getFinalKills() {
        return this.finalKills$delegate.getValue(this, delegatedProperties[1]);
    }

    public final int getFinalDeaths() {
        return this.finalDeaths$delegate.getValue(this, delegatedProperties[2]);
    }

    public final int getBedwarsWins() {
        return this.bedwarsWins$delegate.getValue(this, delegatedProperties[3]);
    }

    public final int getBedwarsLosses() {
        return this.bedwarsLosses$delegate.getValue(this, delegatedProperties[4]);
    }

    public final int getBedsBroken() {
        return this.bedsBroken$delegate.getValue(this, delegatedProperties[5]);
    }

    public final int getBedsLost() {
        return this.bedsLost$delegate.getValue(this, delegatedProperties[6]);
    }

    public final String getFormattedSkywarsLevel() {
        return this.formattedSkywarsLevel;
    }

    public final int getSkywarsExp() {
        return this.skywarsExp$delegate.getValue(this, delegatedProperties[7]);
    }

    public final long getNetworkExp() {
        return this.networkExp;
    }

    public final int getNetworkLevel() {
        return this.networkLevel;
    }

    public final int getSkywarsWins() {
        return this.skywarsWins$delegate.getValue(this, delegatedProperties[8]);
    }

    public final int getSkywarsLosses() {
        return this.skywarsLosses$delegate.getValue(this, delegatedProperties[9]);
    }

    public final int getSkywarsKills() {
        return this.skywarsKills$delegate.getValue(this, delegatedProperties[10]);
    }

    public final int getSkywarsDeaths() {
        return this.skywarsDeaths$delegate.getValue(this, delegatedProperties[11]);
    }

    public final int getSkywarsWinstreak() {
        return this.skywarsWinstreak$delegate.getValue(this, delegatedProperties[12]);
    }

    public final int getDuelsWins() {
        return this.duelsWins$delegate.getValue(this, delegatedProperties[13]);
    }

    public final int getDuelsLosses() {
        return this.duelsLosses$delegate.getValue(this, delegatedProperties[14]);
    }

    public final int getDuelsKills() {
        return this.duelsKills$delegate.getValue(this, delegatedProperties[15]);
    }

    public final int getDuelsDeaths() {
        return this.duelsDeaths$delegate.getValue(this, delegatedProperties[16]);
    }

    public final int getDuelsWinstreak() {
        return this.duelsWinstreak$delegate.getValue(this, delegatedProperties[17]);
    }

    public final String getRankPrefix() {
        String rank = this.getRankFormatter().getPrefix();
        return Intrinsics.areEqual(rank, "§7") ? rank : rank + ' ';
    }

    public final JsonElement getByPath(String path) {
        String[] keys = StringsKt.split(path, new char[]{'.'}, false, 0).toArray(new String[0]);
        return JsonUtil.getPath(this.player, Arrays.copyOf(keys, keys.length));
    }

    private final JsonPathDelegate intStat(String path, int defaultValue) {
        return new JsonPathDelegate(this, path, defaultValue);
    }

    private final JsonObject component1() {
        return this.player;
    }

    public final HypixelData copy(JsonObject player) {
        return new HypixelData(player);
    }

    public static HypixelData copyWithDefaults(HypixelData hypixelData, JsonObject player, int mask, Object marker) {
        if ((mask & 1) != 0) {
            player = hypixelData.player;
        }

        return hypixelData.copy(player);
    }

    @Override
    public String toString() {
        return "HypixelData(player=" + this.player + ')';
    }

    @Override
    public int hashCode() {
        return this.player.hashCode();
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof HypixelData)) {
            return false;
        }

        return Intrinsics.areEqual(this.player, ((HypixelData)other).player);
    }

    @Override
    public boolean isEmpty() {
        return this.player.isEmpty();
    }

    @Override
    public boolean containsKey(Object key) {
        return this.player.containsKey(key);
    }

    @Override
    public boolean containsValue(Object value) {
        return this.player.containsValue(value);
    }

    @Override
    public JsonElement get(Object key) {
        return this.player.get(key);
    }

    @Override
    public int size() {
        return this.player.size();
    }

    @Override
    public Set<String> keySet() {
        return this.player.keySet();
    }

    @Override
    public Collection<JsonElement> values() {
        return this.player.values();
    }

    @Override
    public Set<Entry<String, JsonElement>> entrySet() {
        return this.player.entrySet();
    }

    public JsonElement put(String key, JsonElement value) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement remove(Object key) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    @Override
    public boolean remove(Object key, Object value) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    @Override
    public void putAll(Map<? extends String, ? extends JsonElement> entries) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    @Override
    public void clear() {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    @Override
    public void replaceAll(BiFunction<? super String, ? super JsonElement, ? extends JsonElement> mapping) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement putIfAbsent(String key, JsonElement value) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public boolean replace(String key, JsonElement oldValue, JsonElement newValue) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement replace(String key, JsonElement value) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement computeIfAbsent(String key, Function<? super String, ? extends JsonElement> mapping) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement computeIfPresent(String key, BiFunction<? super String, ? super JsonElement, ? extends JsonElement> mapping) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement compute(String key, BiFunction<? super String, ? super JsonElement, ? extends JsonElement> mapping) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }

    public JsonElement merge(String key, JsonElement value, BiFunction<? super JsonElement, ? super JsonElement, ? extends JsonElement> mapping) {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }
}
