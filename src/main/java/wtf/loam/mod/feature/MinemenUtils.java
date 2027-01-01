package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.MatchResult.Destructured;
import kotlin.text.Regex;
import kotlin.text.RegexOption;
import kotlin.text.StringsKt;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.DisconnectEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.RenderTabOverlayEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.feature.overlay.HeadElement;
import wtf.loam.mod.feature.overlay.NumberTextFactory;
import wtf.loam.mod.feature.overlay.OverlayElement;
import wtf.loam.mod.feature.overlay.OverlayRenderer;
import wtf.loam.mod.feature.overlay.RowElement;
import wtf.loam.mod.feature.overlay.StatColors;
import wtf.loam.mod.feature.overlay.TextElement;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Shows the opponents of a Minemen Club match, with their health and division, instead of the tab list. */
public final class MinemenUtils {
    public static final MinemenUtils INSTANCE = new MinemenUtils();
    private static final Regex opponentsRegex = new Regex("Opponents?: (.+)$", RegexOption.MULTILINE);
    private static final Regex opponentRegex = new Regex("(\\w{1,16})(?: \\(([^)]+)\\))?");
    private static final Regex separatorRegex = new Regex(", | and ");
    private static final Regex matchEndRegex = new Regex("^\\s*(?:Match Results|\\w{1,16} forfeited\\.)", RegexOption.MULTILINE);
    private static List<MinemenOpponent> opponents = CollectionsKt.emptyList();

    private MinemenUtils() {
    }

    private final boolean isOnMinemen() {
        ServerData currentServerData = Utils.getMinecraft().getCurrentServerData();
        if (currentServerData != null && currentServerData.serverIP != null) {
            String host = KotlinCompat.substringBefore(currentServerData.serverIP, ':');
            if (host != null) {
                String lowerCaseHost = host.toLowerCase(Locale.ROOT);
                if (lowerCaseHost != null) {
                    return Intrinsics.areEqual(lowerCaseHost, "minemen.club") || StringsKt.endsWith(lowerCaseHost, ".minemen.club", false);
                }
            }
        }

        return false;
    }

    private final List<MinemenOpponent> parseOpponents(String message) {
        MatchResult matchResult = opponentsRegex.find(message, 0);
        if (matchResult != null) {
            List<String> groupValues = matchResult.getGroupValues();
            if (groupValues != null) {
                String names = groupValues.get(1);
                if (names != null) {
                    List<String> entries = separatorRegex.split(StringsKt.trim(names).toString(), 0);
                    ArrayList<MinemenOpponent> opponents = new ArrayList<>();

                    for (String entry : entries) {
                        MinemenOpponent opponent = null;
                        MatchResult entryMatch = opponentRegex.matchEntire(StringsKt.trim(entry).toString());
                        if (entryMatch != null) {
                            Destructured destructured = entryMatch.getDestructured();
                            if (destructured != null) {
                                String name = destructured.getMatch().getGroupValues().get(1);
                                String division = destructured.getMatch().getGroupValues().get(2);
                                opponent = new MinemenOpponent(name, division.length() == 0 ? null : division);
                            }
                        }

                        if (opponent != null) {
                            opponents.add(opponent);
                        }
                    }

                    return opponents;
                }
            }
        }

        return null;
    }

    private final Integer getHealth(String name) {
        WorldClient world = Utils.getMinecraft().theWorld;
        if (world != null) {
            Scoreboard scoreboard = world.getScoreboard();
            if (scoreboard != null) {
                ScoreObjective healthObjective = scoreboard.getObjectiveInDisplaySlot(2);
                if (healthObjective == null) {
                    return null;
                }

                if (!scoreboard.entityHasObjective(name, healthObjective)) {
                    return null;
                }

                return scoreboard.getValueFromObjective(name, healthObjective).getScorePoints();
            }
        }

        return null;
    }

    private final List<OverlayElement> createRow(MinemenOpponent opponent, boolean showDivision) {
        TextElement nameText = new TextElement(EnumChatFormatting.RED + opponent.getName(), -1);
        OverlayElement nameCell = nameText;
        NetHandlerPlayClient netHandler = Utils.getMinecraft().getNetHandler();
        if (netHandler != null) {
            NetworkPlayerInfo playerInfo = netHandler.getPlayerInfo(opponent.getName());
            if (playerInfo != null) {
                nameCell = new RowElement(
                    new OverlayElement[]{
                        new HeadElement(playerInfo.getLocationSkin(), playerInfo.getGameProfile().getId(), playerInfo.getGameProfile().getName()), nameText
                    },
                    0
                );
            }
        }

        TextElement healthCell = null;
        Integer health = this.getHealth(opponent.getName());
        if (health != null) {
            healthCell = NumberTextFactory.createWithDefaults(TextElement.numbers, health, StatColors.INSTANCE.getHealthColors(), null, 4, null);
        }

        if (healthCell == null) {
            healthCell = new TextElement("" + EnumChatFormatting.GRAY + '?', -1);
        }

        if (!showDivision) {
            return CollectionsKt.listOf(nameCell, healthCell);
        }

        OverlayElement[] row = new OverlayElement[]{nameCell, healthCell, null};
        StringBuilder builder = new StringBuilder().append(EnumChatFormatting.GRAY);
        String division = opponent.getDivision();
        row[2] = new TextElement(builder.append(division == null ? "-" : division).toString(), -1);
        return CollectionsKt.listOf(row);
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S02PacketChat
            && Utils.isChatMessage((S02PacketChat)e.getPacket())
            && LoamMod.INSTANCE.getConfig().isMinemenUtils()
            && this.isOnMinemen()) {
            String message = Utils.getPlainText(((S02PacketChat)e.getPacket()).getChatComponent());
            if (matchEndRegex.containsMatchIn(message)) {
                opponents = CollectionsKt.emptyList();
            } else {
                List<MinemenOpponent> opponents2 = this.parseOpponents(message);
                if (opponents2 != null) {
                    opponents = opponents2;
                }
            }
        }
    }

    @Subscribe
    public final void onDisconnect(DisconnectEvent e) {
        opponents = CollectionsKt.emptyList();
    }

    @Subscribe
    public final void onRenderTabOverlay(RenderTabOverlayEvent e) {
        if (!e.isCancelled() && LoamMod.INSTANCE.getConfig().isMinemenUtils() && this.isOnMinemen() && !opponents.isEmpty()) {
            e.setCancelled(true);
            boolean showDivision = false;
            List<MinemenOpponent> shownOpponents = opponents;
            if (!(shownOpponents instanceof Collection) || !shownOpponents.isEmpty()) {
                for (MinemenOpponent opponent : shownOpponents) {
                    if (opponent.getDivision() != null) {
                        showDivision = true;
                        break;
                    }
                }
            }

            List<String> headers = showDivision ? CollectionsKt.listOf("Name", "HP", "Div") : CollectionsKt.listOf("Name", "HP");
            OverlayRenderer overlayRenderer = LoamMod.INSTANCE.getPlayerRegistry().getOverlayRenderer();
            int width = e.getWidth();
            List<MinemenOpponent> opponents2 = opponents;
            ArrayList<List<OverlayElement>> rows = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(opponents2, 10));

            for (MinemenOpponent opponent : opponents2) {
                rows.add(INSTANCE.createRow(opponent, showDivision));
            }

            overlayRenderer.renderTable(width, headers, rows);
        }
    }
}
