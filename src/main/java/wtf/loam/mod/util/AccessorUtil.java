package wtf.loam.mod.util;

import java.lang.reflect.Field;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiPlayerTabOverlay;
import net.minecraft.network.play.server.S3EPacketTeams;

/** Private Minecraft fields read or written by the mod. */
public final class AccessorUtil {
    public static final AccessorUtil INSTANCE = new AccessorUtil();
    public static Field header;
    public static Field footer;
    public static Field inputField;
    public static Field waitingOnAutocomplete;
    public static Field soundRegistry;
    public static Field teamPrefix;

    private AccessorUtil() {
    }

    public final Field getHeader() {
        if (header != null) {
            return header;
        }

        Intrinsics.throwUninitializedPropertyAccessException("header");
        return null;
    }

    public final void setHeader(Field value) {
        header = value;
    }

    public final Field getFooter() {
        if (footer != null) {
            return footer;
        }

        Intrinsics.throwUninitializedPropertyAccessException("footer");
        return null;
    }

    public final void setFooter(Field value) {
        footer = value;
    }

    public final Field getInputField() {
        if (inputField != null) {
            return inputField;
        }

        Intrinsics.throwUninitializedPropertyAccessException("inputField");
        return null;
    }

    public final void setInputField(Field value) {
        inputField = value;
    }

    public final Field getWaitingOnAutocomplete() {
        if (waitingOnAutocomplete != null) {
            return waitingOnAutocomplete;
        }

        Intrinsics.throwUninitializedPropertyAccessException("waitingOnAutocomplete");
        return null;
    }

    public final void setWaitingOnAutocomplete(Field value) {
        waitingOnAutocomplete = value;
    }

    public final Field getSoundRegistry() {
        if (soundRegistry != null) {
            return soundRegistry;
        }

        Intrinsics.throwUninitializedPropertyAccessException("soundRegistry");
        return null;
    }

    public final void setSoundRegistry(Field value) {
        soundRegistry = value;
    }

    public final Field getTeamPrefix() {
        if (teamPrefix != null) {
            return teamPrefix;
        }

        Intrinsics.throwUninitializedPropertyAccessException("teamPrefix");
        return null;
    }

    public final void setTeamPrefix(Field value) {
        teamPrefix = value;
    }

    public final void init() {
        try {
            Field header = GuiPlayerTabOverlay.class.getDeclaredField(SrgNames.map("field_175256_i"));
            header.setAccessible(true);
            this.setHeader(header);
            Field footer = GuiPlayerTabOverlay.class.getDeclaredField(SrgNames.map("field_175255_h"));
            footer.setAccessible(true);
            this.setFooter(footer);
            Field inputField = GuiChat.class.getDeclaredField(SrgNames.map("field_146415_a"));
            inputField.setAccessible(true);
            this.setInputField(inputField);
            Field waitingOnAutocomplete = GuiChat.class.getDeclaredField(SrgNames.map("field_146414_r"));
            waitingOnAutocomplete.setAccessible(true);
            this.setWaitingOnAutocomplete(waitingOnAutocomplete);
            Field soundRegistry = SoundHandler.class.getDeclaredField(SrgNames.map("field_147697_e"));
            soundRegistry.setAccessible(true);
            this.setSoundRegistry(soundRegistry);
            Field teamPrefix = S3EPacketTeams.class.getDeclaredField(SrgNames.map("field_149319_c"));
            teamPrefix.setAccessible(true);
            this.setTeamPrefix(teamPrefix);
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }
}
