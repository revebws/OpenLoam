package wtf.loam.mod.util;

/** Ranks that cannot be bought. */
public enum SpecialRank {
    ADMIN("§c[ADMIN]", "§c"),
    GAME_MASTER("§2[GM]", "§2"),
    YOUTUBER("§c[§fYOUTUBE§c]", "§c"),
    STAFF("§c[§6ዞ§c]", "§c");

    final String prefix;
    final String color;
    private static final SpecialRank[] values = new SpecialRank[]{ADMIN, GAME_MASTER, YOUTUBER, STAFF};

    public String getPrefix() {
        return this.prefix;
    }

    public String getColor() {
        return this.color;
    }

    SpecialRank(String prefix, String color) {
        this.prefix = prefix;
        this.color = color;
    }
}
