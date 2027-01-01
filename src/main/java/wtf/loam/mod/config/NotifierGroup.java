package wtf.loam.mod.config;

/** The options shared by all notifiers: sound, title, message and the sound to play. */
public final class NotifierGroup {
    private final ToggleOption soundToggle;
    private final ToggleOption titleToggle;
    private final ToggleOption messageToggle;
    private final Option<String> soundName;

    public NotifierGroup(OptionGroup group, String defaultSound) {
        this.soundToggle = OptionGroup.toggleWithDefaults(group, "Sound", null, false, 6, null);
        this.titleToggle = OptionGroup.toggleWithDefaults(group, "Title", null, false, 6, null);
        this.messageToggle = OptionGroup.toggleWithDefaults(group, "Message", null, false, 6, null);
        this.soundName = group.sound("Sound Name", "Minecraft sound name to play, for example note.pling", defaultSound)
            .enabledWhen(() -> this.soundToggle.get());
    }

    public final ToggleOption getSoundToggle() {
        return this.soundToggle;
    }

    public final ToggleOption getTitleToggle() {
        return this.titleToggle;
    }

    public final ToggleOption getMessageToggle() {
        return this.messageToggle;
    }

    public final Option<String> getSoundName() {
        return this.soundName;
    }

    public final NotifierMode getMode() {
        return new NotifierMode(this.soundToggle.get(), this.titleToggle.get(), this.messageToggle.get());
    }
}
