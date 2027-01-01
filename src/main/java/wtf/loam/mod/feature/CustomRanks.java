package wtf.loam.mod.feature;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.BooleanRef;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.DataWatcher.WatchableObject;
import net.minecraft.event.HoverEvent;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S38PacketPlayerListItem.Action;
import net.minecraft.network.play.server.S38PacketPlayerListItem.AddPlayerData;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.api.API;
import wtf.loam.mod.config.CustomRankSettings;
import wtf.loam.mod.event.ReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.AccessorUtil;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Shows the custom ranks given by the Loam API in place of the Hypixel ones, by rewriting incoming packets. */
public final class CustomRanks {
    public static final CustomRanks INSTANCE = new CustomRanks();
    private static volatile Map<UUID, String> ranksByUuid = MapsKt.emptyMap();
    private static final ConcurrentHashMap<String, String> ranksByName = new ConcurrentHashMap<>();
    private static final Regex RANKED_NAME = new Regex(
        "(?:§.)*\\[(?:§.)*(?:VIP|MVP|YOUTUBE|ADMIN|GM|MOD|HELPER|OWNER|STAFF|MOJANG|EVENTS|MCP|INNIT|PIG)(?:§.|\\+)*](?:§.)* (?:§.)*(\\w{1,16})(?!\\w)"
    );
    private static final Regex RANK_PREFIX = new Regex("^\\[(VIP\\+?|MVP\\+{0,2}|YOUTUBE|ADMIN|GM|MOD|HELPER|OWNER|STAFF|MOJANG|EVENTS|MCP|INNIT|PIG\\+{3})]\\s*$");
    private static final Regex FORMATTING_CODE = new Regex("§.");
    private static final Regex COLORED_NAME = new Regex("(§[0-9a-fA-F])((?:§[k-orK-OR])*)(\\w{1,16})(?!\\w)");
    private static final Regex PLAYER_MESSAGE = new Regex("^(?:\\[[^\\]]*] )*\\w{1,16}(?: \\[[^\\]]*])?: ");
    private static final List<String> PARTY_PREFIXES = CollectionsKt.listOf("Party > ", "P > ");
    private static final List<String> GUILD_PREFIXES = CollectionsKt.listOf("Guild > ", "G > ", "Officer > ", "O > ");
    private static final List<String> FRIEND_PREFIXES = CollectionsKt.listOf("Friend > ", "F > ");
    private static final byte ACTION_BAR_TYPE = 2;
    private static final char NON_TEXT_PLACEHOLDER = '\u0000';

    private CustomRanks() {
    }

    private final CustomRankSettings getSettings() {
        return LoamMod.INSTANCE.getConfig().getCustomRanks();
    }

    private final void setRanks(Map<UUID, String> ranks) {
        ranksByUuid = ranks;

        for (Entry<UUID, String> entry : ranks.entrySet()) {
            UUID uuid = entry.getKey();
            String rank = entry.getValue();
            Function1<Pair<String, UUID>, Unit> storeRank = profile -> {
                if (profile != null) {
                    ranksByName.put(profile.component1().toLowerCase(Locale.ROOT), rank);
                }

                return Unit.INSTANCE;
            };
            Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, () -> API.INSTANCE.fetchUuid(uuid.toString())).thenAccept(profile -> storeRank.invoke(profile)));
        }
    }

    @Subscribe
    public final void onReceivePacket(ReceivePacketEvent e) {
        Packet<?> packet = e.getPacket();
        if (packet instanceof S38PacketPlayerListItem) {
            this.handlePlayerList((S38PacketPlayerListItem)packet);
        }

        if (ranksByName.isEmpty()) {
            return;
        }

        if (packet instanceof S02PacketChat) {
            S02PacketChat chatPacket = (S02PacketChat)packet;
            IChatComponent replaced = this.replaceRanks(chatPacket.getChatComponent());
            if (replaced != null && INSTANCE.isEnabledForMessage(chatPacket)) {
                e.setPacket(new S02PacketChat(replaced, chatPacket.getType()));
            }
        } else if (packet instanceof S45PacketTitle) {
            if (this.getSettings().isTitles()) {
                S45PacketTitle titlePacket = (S45PacketTitle)packet;
                IChatComponent message = titlePacket.getMessage();
                if (message != null) {
                    IChatComponent replaced = this.replaceRanks(message);
                    if (replaced != null) {
                        e.setPacket(
                            new S45PacketTitle(
                                titlePacket.getType(), replaced, titlePacket.getFadeInTime(), titlePacket.getDisplayTime(), titlePacket.getFadeOutTime()
                            )
                        );
                    }
                }
            }
        } else if (packet instanceof S3EPacketTeams) {
            if (this.getSettings().isTab()) {
                this.handleTeams((S3EPacketTeams)packet);
            }
        } else if (packet instanceof S2FPacketSetSlot) {
            if (this.getSettings().isMenus()) {
                ItemStack itemStack = ((S2FPacketSetSlot)packet).func_149174_e();
                if (itemStack != null) {
                    this.replaceRanksInItem(itemStack);
                }
            }
        } else if (packet instanceof S30PacketWindowItems) {
            if (this.getSettings().isMenus()) {
                for (ItemStack itemStack : ((S30PacketWindowItems)packet).getItemStacks()) {
                    if (itemStack != null) {
                        INSTANCE.replaceRanksInItem(itemStack);
                    }
                }
            }
        } else if (packet instanceof S0FPacketSpawnMob) {
            if (this.getSettings().isHolograms()) {
                List<WatchableObject> metadata = ((S0FPacketSpawnMob)packet).func_149027_c();
                if (metadata != null) {
                    for (WatchableObject watchableObject : metadata) {
                        this.replaceRanksInHologram(watchableObject);
                    }
                }
            }
        } else if (packet instanceof S1CPacketEntityMetadata && this.getSettings().isHolograms()) {
            List<WatchableObject> metadata = ((S1CPacketEntityMetadata)packet).func_149376_c();
            if (metadata != null) {
                for (WatchableObject watchableObject : metadata) {
                    this.replaceRanksInHologram(watchableObject);
                }
            }
        }
    }

    private final void handlePlayerList(S38PacketPlayerListItem packet) {
        if (packet.getAction() != Action.ADD_PLAYER) {
            return;
        }

        EntityPlayerSP player = Utils.getMinecraft().thePlayer;
        UUID ownUuid = player != null ? player.getUniqueID() : null;
        EntityPlayerSP samePlayer = Utils.getMinecraft().thePlayer;
        String ownName = samePlayer != null ? samePlayer.getName() : null;

        for (AddPlayerData addPlayerData : packet.getEntries()) {
            GameProfile gameProfile = addPlayerData.getProfile();
            // Skip entries with our own uuid but another name (we are nicked)
            if (gameProfile != null && (!Intrinsics.areEqual(gameProfile.getId(), ownUuid) || StringsKt.equals(gameProfile.getName(), ownName, true))) {
                String rank = ranksByUuid.get(gameProfile.getId());
                if (rank != null) {
                    ranksByName.put(gameProfile.getName().toLowerCase(Locale.ROOT), rank);
                }
            }
        }
    }

    private final boolean isEnabledForMessage(S02PacketChat packet) {
        if (packet.getType() == ACTION_BAR_TYPE) {
            return this.getSettings().isTitles();
        }

        String message = StringsKt.trimStart(Utils.getPlainText(packet.getChatComponent()), '\n', ' ', '-');
        String lowerMessage = message.toLowerCase(Locale.ROOT);
        if (StringsKt.startsWith(message, "From ", false) || StringsKt.startsWith(message, "To ", false)) {
            return this.getSettings().isMessages();
        }

        List<String> partyPrefixes = PARTY_PREFIXES;
        if (!(partyPrefixes instanceof Collection && partyPrefixes.isEmpty())) {
            for (String prefix : partyPrefixes) {
                if (StringsKt.startsWith(message, prefix, false)) {
                    return this.getSettings().isParty();
                }
            }
        }

        List<String> guildPrefixes = GUILD_PREFIXES;
        if (!(guildPrefixes instanceof Collection && guildPrefixes.isEmpty())) {
            for (String prefix : guildPrefixes) {
                if (StringsKt.startsWith(message, prefix, false)) {
                    return this.getSettings().isGuild();
                }
            }
        }

        List<String> friendPrefixes = FRIEND_PREFIXES;
        if (!(friendPrefixes instanceof Collection && friendPrefixes.isEmpty())) {
            for (String prefix : friendPrefixes) {
                if (StringsKt.startsWith(message, prefix, false)) {
                    return this.getSettings().isFriends();
                }
            }
        }

        if (PLAYER_MESSAGE.containsMatchIn(message)) {
            return this.getSettings().isChat();
        }

        if (StringsKt.contains(lowerMessage, "party", false)) {
            return this.getSettings().isParty();
        }

        if (StringsKt.contains(lowerMessage, "guild", false)) {
            return this.getSettings().isGuild();
        }

        return StringsKt.contains(lowerMessage, "friend", false) ? this.getSettings().isFriends() : this.getSettings().isChat();
    }

    private final void handleTeams(S3EPacketTeams packet) {
        try {
            WorldClient world = Utils.getMinecraft().theWorld;
            Scoreboard scoreboard = world != null ? world.getScoreboard() : null;
            ScorePlayerTeam team = scoreboard != null ? scoreboard.getTeam(packet.getName()) : null;

            Collection<String> players;
            switch (packet.getAction()) {
                case 0: // team created
                    players = packet.getPlayers();
                    break;
                case 2: // team info updated
                    if (team == null) {
                        return;
                    }

                    players = team.getMembershipCollection();
                    if (players == null) {
                        return;
                    }
                    break;
                case 3: // players added
                    if (team == null) {
                        return;
                    }

                    Collection<String> currentPlayers = team.getMembershipCollection();
                    if (currentPlayers == null) {
                        return;
                    }

                    players = CollectionsKt.plus(currentPlayers, packet.getPlayers());
                    break;
                default:
                    return;
            }

            String playerName = CollectionsKt.singleOrNull(players);
            if (playerName == null) {
                return;
            }

            String rank = this.findRankByTabName(playerName);
            if (rank == null) {
                return;
            }

            if (packet.getAction() == 3) {
                if (team != null && this.isRankOrBlank(team.getColorPrefix())) {
                    team.setNamePrefix(rank);
                }
            } else if (this.isRankOrBlank(packet.getPrefix())) {
                AccessorUtil.INSTANCE.getTeamPrefix().set(packet, rank);
            }
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    private final String findRankByTabName(String playerName) {
        Collection<NetworkPlayerInfo> tabPlayers = Utils.getTabPlayers(Utils.getMinecraft());
        List<GameProfile> gameProfiles = new ArrayList<>();

        for (NetworkPlayerInfo networkPlayerInfo : tabPlayers) {
            GameProfile gameProfile = networkPlayerInfo.getGameProfile();
            if (gameProfile != null) {
                gameProfiles.add(gameProfile);
            }
        }

        GameProfile rankedProfile = null;

        for (GameProfile gameProfile : gameProfiles) {
            if (StringsKt.equals(gameProfile.getName(), playerName, true) && ranksByUuid.containsKey(gameProfile.getId())) {
                rankedProfile = gameProfile;
                break;
            }
        }

        return rankedProfile != null ? ranksByUuid.get(rankedProfile.getId()) : null;
    }

    private final boolean isRankOrBlank(String prefix) {
        String plainPrefix = FORMATTING_CODE.replace(prefix, "");
        return StringsKt.isBlank(plainPrefix) || RANK_PREFIX.matches(plainPrefix);
    }

    private final void replaceRanksInItem(ItemStack itemStack) {
        NBTTagCompound nbtTagCompound = itemStack.getTagCompound();
        if (nbtTagCompound != null && nbtTagCompound.hasKey("display", 10)) {
            NBTTagCompound display = nbtTagCompound.getCompoundTag("display");
            if (display.hasKey("Name", 8)) {
                String newName = this.replaceRanksInText(display.getString("Name"));
                if (newName != null) {
                    display.setString("Name", newName);
                }
            }

            NBTTagList lore = display.getTagList("Lore", 8);

            for (int line = 0, lineCount = lore.tagCount(); line < lineCount; line++) {
                String newLine = this.replaceRanksInText(lore.getStringTagAt(line));
                if (newLine != null) {
                    lore.set(line, new NBTTagString(newLine));
                }
            }
        }
    }

    private final void replaceRanksInHologram(WatchableObject watchableObject) {
        // Data watcher entry 2 is the custom name of the entity
        if (watchableObject.getDataValueId() == 2) {
            Object value = watchableObject.getObject();
            String customName = value instanceof String ? (String)value : null;
            if (customName != null && this.containsRankedName(customName)) {
                String newName = this.replaceRanksInText(customName);
                if (newName == null) {
                    newName = this.addRanksToColoredNames(customName);
                }

                if (newName != null) {
                    watchableObject.setObject(newName);
                }
            }
        }
    }

    private final String addRanksToColoredNames(String text) {
        BooleanRef replaced = new BooleanRef();
        String newText = COLORED_NAME.replace(text, match -> {
            Destructured destructured = match.getDestructured();
            String color = destructured.getMatch().getGroupValues().get(1);
            String styles = destructured.getMatch().getGroupValues().get(2);
            String playerName = destructured.getMatch().getGroupValues().get(3);
            String rank = ranksByName.get(playerName.toLowerCase(Locale.ROOT));
            if (rank == null) {
                return match.getValue();
            }

            replaced.element = true;
            int end = match.getRange().getLast() + 1;
            // Give the original formatting back to the text that follows the name
            String restored = end < text.length() && text.charAt(end) != '§' ? color + styles : "";
            return INSTANCE.getActiveFormatting(rank) + styles + playerName + restored;
        });
        return replaced.element ? newText : null;
    }

    private final boolean containsRankedName(String text) {
        String lowerText = text.toLowerCase(Locale.ROOT);
        Set<String> playerNames = ranksByName.keySet();
        if (playerNames instanceof Collection && playerNames.isEmpty()) {
            return false;
        }

        for (String playerName : playerNames) {
            if (StringsKt.contains(lowerText, playerName, false)) {
                return true;
            }
        }

        return false;
    }

    private final boolean hoverContainsRankedName(IChatComponent component) {
        HoverEvent hoverEvent = component.getChatStyle().getChatHoverEvent();
        if ((hoverEvent != null ? hoverEvent.getAction() : null) == HoverEvent.Action.SHOW_TEXT
            && this.containsRankedName(hoverEvent.getValue().getUnformattedText())) {
            return true;
        }

        List<IChatComponent> siblings = component.getSiblings();
        if (siblings instanceof Collection && siblings.isEmpty()) {
            return false;
        }

        for (IChatComponent sibling : siblings) {
            if (this.hoverContainsRankedName(sibling)) {
                return true;
            }
        }

        return false;
    }

    private final String replaceRanksInText(String text) {
        if (!this.containsRankedName(text)) {
            return null;
        }

        BooleanRef replaced = new BooleanRef();
        String newText = RANKED_NAME.replace(text, match -> {
            String playerName = match.getGroupValues().get(1);
            String rank = ranksByName.get(playerName.toLowerCase(Locale.ROOT));
            if (rank == null) {
                return match.getValue();
            }

            replaced.element = true;
            int end = match.getRange().getLast() + 1;
            return rank + playerName + (end < text.length() ? "§r" + INSTANCE.getActiveFormatting(text.substring(0, end)) : "");
        });
        return replaced.element ? newText : null;
    }

    /** Returns a copy of the component with the custom ranks, or null if there is nothing to replace. */
    private final IChatComponent replaceRanks(IChatComponent component) {
        boolean textHasRankedName = this.containsRankedName(component.getUnformattedText());
        boolean hoverHasRankedName = this.hoverContainsRankedName(component);
        if (!textHasRankedName && !hoverHasRankedName) {
            return null;
        }

        List<IChatComponent> components = new ArrayList<>();
        this.collectComponents(component, components);
        List<String> texts = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(components, 10));

        for (IChatComponent part : components) {
            texts.add(
                (part instanceof ChatComponentText ? part : null) != null
                    ? (part instanceof ChatComponentText ? (ChatComponentText)part : null).getChatComponentText_TextValue()
                    : null
            );
        }

        // Ranks can be split over several components: search in the joined text, then map the matches back to each part
        int[] offsets = new int[components.size()];
        StringBuilder joinedText = new StringBuilder();
        int index = 0;

        for (String text : texts) {
            int current = index++;
            if (current < 0) {
                CollectionsKt.throwIndexOverflow();
            }

            offsets[current] = joinedText.length();
            joinedText.append(text != null ? text : (Object)NON_TEXT_PLACEHOLDER);
        }

        List<Pair<MatchResult, String>> rankMatches = SequencesKt.toList(SequencesKt.mapNotNull(RANKED_NAME.findAll(joinedText, 0), match -> {
            String rank = ranksByName.get(match.getGroupValues().get(1).toLowerCase(Locale.ROOT));
            return rank != null ? TuplesKt.to(match, rank) : null;
        }));
        if (rankMatches.isEmpty() && !hoverHasRankedName) {
            return null;
        }

        List<String> newTexts = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(texts, 10));
        int partIndex = 0;

        for (String text : texts) {
            int current = partIndex++;
            if (current < 0) {
                CollectionsKt.throwIndexOverflow();
            }

            newTexts.add(
                text != null && !rankMatches.isEmpty() ? INSTANCE.replaceRanksInPart(components.get(current), text, offsets[current], rankMatches) : text
            );
        }

        ComponentTextReplacer replacer = new ComponentTextReplacer(newTexts, !rankMatches.isEmpty());
        IChatComponent replaced = replacer.replace(component);
        return replacer.isChanged() ? replaced : null;
    }

    private final void collectComponents(IChatComponent component, List<IChatComponent> components) {
        components.add(component);

        for (IChatComponent sibling : component.getSiblings()) {
            INSTANCE.collectComponents(sibling, components);
        }
    }

    /** Applies to one component the matches found in the joined text; start is the offset of the component in that text. */
    private final String replaceRanksInPart(IChatComponent component, String text, int start, List<Pair<MatchResult, String>> rankMatches) {
        int end = start + text.length();
        StringBuilder builder = new StringBuilder();
        int position = start;

        for (Pair<MatchResult, String> rankMatch : rankMatches) {
            MatchResult match = rankMatch.component1();
            String rank = rankMatch.component2();
            int matchStart = match.getRange().getFirst();
            int matchEnd = match.getRange().getLast() + 1;
            if (matchEnd > start && matchStart < end) {
                if (matchStart >= start) {
                    builder.append(text, position - start, matchStart - start);
                    builder.append(rank).append(match.getGroupValues().get(1));
                }

                if (matchEnd < end) {
                    builder.append("§r")
                        .append(component.getChatStyle().getFormattingCode())
                        .append(this.getActiveFormatting(text.substring(0, matchEnd - start)));
                    position = matchEnd;
                } else {
                    position = end;
                }
            }
        }

        builder.append(text, position - start, text.length());
        return builder.toString();
    }

    /** Returns the formatting codes still active at the end of the text. */
    private final String getActiveFormatting(String text) {
        String color = "";
        StringBuilder styles = new StringBuilder();

        for (MatchResult match : SequencesKt.asIterable(FORMATTING_CODE.findAll(text, 0))) {
            char code = Character.toLowerCase(match.getValue().charAt(1));
            if ('0' <= code && code < '9' + 1 || 'a' <= code && code < 'f' + 1) {
                color = match.getValue();
                StringsKt.clear(styles);
            } else if (code == 'r') {
                color = "";
                StringsKt.clear(styles);
            } else {
                styles.append(match.getValue());
            }
        }

        return color + styles;
    }

    public static final IChatComponent replaceRanks(CustomRanks customRanks, IChatComponent component) {
        return customRanks.replaceRanks(component);
    }

    public static final void setRanks(CustomRanks customRanks, Map<UUID, String> ranks) {
        customRanks.setRanks(ranks);
    }

    static {
        Utils.logErrors(Utils.supplyAsync(LoamMod.INSTANCE, () -> API.INSTANCE.fetchRanks()).thenAccept(ranks -> setRanks(INSTANCE, ranks)));
    }
}
