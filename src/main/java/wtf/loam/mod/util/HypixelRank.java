package wtf.loam.mod.util;

/** Ranks that can be bought on Hypixel. */
public enum HypixelRank {
    NONE("§7", "§7"),
    VIP("§a[VIP]", "§a"),
    VIP_PLUS("§a[VIP§6+§a]", "§a"),
    MVP("§b[MVP]", "§b"),
    MVP_PLUS("§b[MVPx+§b]", "§b");

    final String prefix;
    final String color;
    private static final HypixelRank[] values = new HypixelRank[]{NONE, VIP, VIP_PLUS, MVP, MVP_PLUS};

    public String getPrefix() {
        return this.prefix;
    }

    public String getColor() {
        return this.color;
    }

    HypixelRank(String prefix, String color) {
        this.prefix = prefix;
        this.color = color;
    }
}
