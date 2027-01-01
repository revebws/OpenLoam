package wtf.loam.mod.feature;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import kotlin.collections.CollectionsKt;
import kotlin.random.Random;
import kotlin.text.StringsKt;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S45PacketTitle.Type;
import net.minecraft.util.IChatComponent;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.config.LegacyConfig;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.event.TickEvent;
import wtf.loam.mod.event.WorldChangeEvent;
import wtf.loam.mod.util.Utils;

/** Sends the configured messages in chat at the end of a Hypixel game. */
public final class AutoGG {
    private static final AutoGG.Companion companion = new AutoGG.Companion();
    private final List<TimedMessage> pendingMessages = new ArrayList<>();
    private boolean sent;
    private String lastTitle = "";
    private long lastTitleTime;
    private final List<String> gameEndMarkers = CollectionsKt.listOf(
        "Winner #1 (",
        "Top Survivors",
        "Winners - ",
        "Winners: ",
        "Winner: ",
        "Winning Team: ",
        " won the game!",
        "Top Seeker: ",
        "Last team standing!",
        "1st Place: ",
        "1st Killer - ",
        "1st Place - ",
        " - Damage Dealt - ",
        "Damage Dealt: ",
        "Winning Team -",
        "1st - ",
        " Duel - ",
        "Most Wool Placed  -"
    );
    private final List<String> winTitles = CollectionsKt.listOf("VICTORY", "YOU WIN", "WINNER");
    public static final long TITLE_MAX_AGE = 15000L;

    @Subscribe
    public final void onWorldChange(WorldChangeEvent e) {
        synchronized (this.pendingMessages) {
            this.pendingMessages.clear();
        }

        this.sent = false;
        this.lastTitle = "";
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        Packet<?> packet = e.getPacket();
        if (packet instanceof S45PacketTitle && ((S45PacketTitle)packet).getType() == Type.TITLE) {
            IChatComponent message = ((S45PacketTitle)packet).getMessage();
            String title = message != null ? message.getUnformattedText() : null;
            this.lastTitle = title != null ? title : "";
            this.lastTitleTime = System.currentTimeMillis();
        } else if (packet instanceof S02PacketChat && Utils.isChatMessage((S02PacketChat)packet)) {
            LegacyConfig config = LoamMod.INSTANCE.getConfig();
            if (config.isAutoGG() && !this.sent && LoamMod.INSTANCE.getGameDetector().isInGame()) {
                String message = Utils.getPlainText(((S02PacketChat)packet).getChatComponent());
                if (StringsKt.startsWith(message, " ", false) && !StringsKt.startsWith(message, " + ", false)) {
                    List<String> markers = this.gameEndMarkers;
                    boolean gameEnded = false;
                    if (!(markers instanceof Collection && markers.isEmpty())) {
                        for (String marker : markers) {
                            if (StringsKt.contains(message, marker, false)) {
                                gameEnded = true;
                                break;
                            }
                        }
                    }

                    if (gameEnded) {
                        this.sent = true;
                        long now = System.currentTimeMillis();
                        synchronized (this.pendingMessages) {
                            this.pendingMessages
                                .add(
                                    new TimedMessage(
                                        now + config.getAutoGGFirstDelay(),
                                        () -> this.pickMessage(this.hasWon() ? config.getAutoGGWinMessage() : config.getAutoGGLossMessage())
                                    )
                                );
                            this.pendingMessages.add(new TimedMessage(now + config.getAutoGGSecondDelay(), () -> this.pickMessage(config.getAutoGGSecondMessage())));
                        }
                    }
                }
            }
        }
    }

    @Subscribe
    public final void onTick(TickEvent e) {
        long now = System.currentTimeMillis();
        List<TimedMessage> dueMessages;
        synchronized (this.pendingMessages) {
            dueMessages = new ArrayList<>();

            for (TimedMessage timedMessage : this.pendingMessages) {
                if (timedMessage.getSendAt() <= now) {
                    dueMessages.add(timedMessage);
                }
            }

            this.pendingMessages.removeAll(dueMessages);
        }

        for (TimedMessage timedMessage : dueMessages) {
            String message = timedMessage.getMessage().invoke();
            if (message != null) {
                EntityPlayerSP player = Utils.getMinecraft().thePlayer;
                if (player != null) {
                    player.sendChatMessage("/achat " + message);
                }
            }
        }
    }

    private final boolean hasWon() {
        if (System.currentTimeMillis() - this.lastTitleTime > TITLE_MAX_AGE) {
            return false;
        }

        String title = this.lastTitle.toUpperCase(Locale.ROOT);
        List<String> winTitles = this.winTitles;
        if (winTitles instanceof Collection && winTitles.isEmpty()) {
            return false;
        }

        for (String winTitle : winTitles) {
            if (StringsKt.contains(title, winTitle, false)) {
                return true;
            }
        }

        return false;
    }

    /** Picks one of the messages separated by semicolons, or returns null if there is none. */
    private final String pickMessage(String messages) {
        List<String> parts = StringsKt.split(messages, new String[]{";"}, false, 0);
        List<String> trimmedParts = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(parts, 10));

        for (String part : parts) {
            trimmedParts.add(StringsKt.trim(part).toString());
        }

        List<String> choices = new ArrayList<>();

        for (String part : trimmedParts) {
            if (part.length() > 0) {
                choices.add(part);
            }
        }

        String message = CollectionsKt.randomOrNull(choices, Random.Default);
        if (message == null) {
            return null;
        }

        return LoamMod.INSTANCE.getConfig().isAutoGGRandomCase() ? this.randomizeCase(message) : message;
    }

    private final String randomizeCase(String message) {
        List<Character> characters = new ArrayList<>(message.length());

        for (int i = 0; i < message.length(); i++) {
            char character = message.charAt(i);
            characters.add(Random.Default.nextBoolean() ? Character.toUpperCase(character) : Character.toLowerCase(character));
        }

        return CollectionsKt.joinToString(characters, "", "", "", -1, "...", null);
    }

    public static final class Companion {
        Companion() {
        }
    }
}
