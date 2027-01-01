package wtf.loam.mod.feature;

import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.ClickEvent.Action;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.IChatComponent.Serializer;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.KeyPressEvent;
import wtf.loam.mod.event.PreReceivePacketEvent;
import wtf.loam.mod.event.Subscribe;
import wtf.loam.mod.util.ChatBuilder;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.Utils;

/** Asks Hypixel for random nicks on a key press and reads the offered nick from the book it opens. */
public final class NickGenerator {
    private final Regex nickCommandRegex = new Regex("/nick actuallyset (\\w+)");
    private long requestTime;

    public final Regex getNickCommandRegex() {
        return this.nickCommandRegex;
    }

    public final long getRequestTime() {
        return this.requestTime;
    }

    public final void setRequestTime(long requestTime) {
        this.requestTime = requestTime;
    }

    public final boolean isWaitingForNick() {
        return System.currentTimeMillis() - this.requestTime < 10000L;
    }

    public final String findOfferedNick(IChatComponent component) {
        ChatStyle chatStyle = component.getChatStyle();
        ClickEvent clickEvent = chatStyle != null ? chatStyle.getChatClickEvent() : null;
        if (clickEvent != null && clickEvent.getAction() == Action.RUN_COMMAND) {
            MatchResult matchResult = this.nickCommandRegex.find(clickEvent.getValue(), 0);
            if (matchResult != null) {
                return matchResult.getGroupValues().get(1);
            }
        }

        for (IChatComponent sibling : component.getSiblings()) {
            String nick = this.findOfferedNick(sibling);
            if (nick != null) {
                return nick;
            }
        }

        return null;
    }

    @Subscribe
    public final void onPreReceivePacket(PreReceivePacketEvent e) {
        if (e.getPacket() instanceof S3FPacketCustomPayload
            && this.isWaitingForNick()
            && Intrinsics.areEqual(((S3FPacketCustomPayload)e.getPacket()).getChannelName(), "MC|BOpen")) {
            ItemStack itemStack = Utils.getMinecraft().thePlayer.getCurrentEquippedItem();
            if (itemStack != null && Intrinsics.areEqual(itemStack.getItem(), Items.written_book)) {
                NBTTagCompound tagCompound = itemStack.getTagCompound();
                if (tagCompound != null) {
                    NBTTagList nbtTagList = tagCompound.getTagList("pages", 8);
                    if (nbtTagList != null) {
                        int page = 0;

                        for (int pageCount = nbtTagList.tagCount(); page < pageCount; page++) {
                            String pageJson = nbtTagList.getStringTagAt(page);
                            if (pageJson != null) {
                                Object pageOrFailure;
                                try {
                                    pageOrFailure = Serializer.jsonToComponent(pageJson);
                                } catch (Throwable throwable) {
                                    pageOrFailure = ResultKt.createFailure(throwable);
                                }

                                if (KotlinCompat.exceptionOrNull(pageOrFailure) == null) {
                                    String foundNick = this.findOfferedNick((IChatComponent)pageOrFailure);
                                    if (foundNick != null) {
                                        this.showNick(foundNick);
                                        this.requestTime = 0L;
                                        e.setCancelled(true);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public final void showNick(String nick) {
        Utils.printChat(message -> {
            ChatBuilder.textWithDefaults(message, "Found: ", EnumChatFormatting.WHITE, null, 4, null);
            message.text(nick, EnumChatFormatting.AQUA, nickText -> {
                nickText.setBold(true);
                return Unit.INSTANCE;
            });
            message.space();
            message.text("[ACCEPT]", EnumChatFormatting.GREEN, button -> {
                button.setBold(true);
                button.hover(hover -> {
                    ChatBuilder.textWithDefaults(hover, "Change your nick to ", EnumChatFormatting.GREEN, null, 4, null);
                    ChatBuilder.textWithDefaults(hover, nick, EnumChatFormatting.AQUA, null, 4, null);
                    ChatBuilder.textWithDefaults(hover, ".", EnumChatFormatting.GREEN, null, 4, null);
                    return Unit.INSTANCE;
                });
                button.runCommand("/nick actuallyset " + nick + " respawn");
                return Unit.INSTANCE;
            });
            message.space();
            message.text("[CHECK CAPE]", EnumChatFormatting.LIGHT_PURPLE, button -> {
                button.setBold(true);
                button.hover(hover -> {
                    ChatBuilder.textWithDefaults(hover, "Checks to see if ", EnumChatFormatting.GREEN, null, 4, null);
                    ChatBuilder.textWithDefaults(hover, nick, EnumChatFormatting.AQUA, null, 4, null);
                    ChatBuilder.textWithDefaults(hover, " has a cape. Don't use this too often.", EnumChatFormatting.GREEN, null, 4, null);
                    return Unit.INSTANCE;
                });
                button.runCommand("/findcape " + nick);
                return Unit.INSTANCE;
            });
            return Unit.INSTANCE;
        });
    }

    @Subscribe
    public final void onKeyPress(KeyPressEvent e) {
        if (LoamMod.INSTANCE.getKeybindings().getNickKey().isPressed() && !this.isWaitingForNick()) {
            Utils.printMessage("Generating nick...");
            Utils.getMinecraft().thePlayer.sendChatMessage("/nick help setrandom");
            this.requestTime = System.currentTimeMillis();
        }
    }
}
