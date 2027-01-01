package wtf.loam.mod.util;

import java.util.HashMap;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonPrimitive;

/** Reads the rank of a player from the Hypixel API and formats it. */
public class RankFormatter {
    private final char colorChar = '§';
    private final HashMap<String, String> colorCodes = new ColorCodes(this);
    private String customPrefix = null;
    private SpecialRank specialRank = null;
    private boolean superstar = false;
    private HypixelRank packageRank = HypixelRank.NONE;
    private String superstarColor = "§6";
    private String plusColor = "§c";

    public RankFormatter(JsonObject player) {
        if (player.containsKey("prefix")) {
            String prefix = getString(player, "prefix");
            if (!prefix.equals("NONE") && !prefix.isEmpty()) {
                this.customPrefix = prefix;
                return;
            }
        }

        if (player.containsKey("rank")) {
            String rank = getString(player, "rank");
            if (!rank.equals("NONE") && !rank.isEmpty() && !rank.equals("NORMAL")) {
                try {
                    this.specialRank = SpecialRank.valueOf(rank);
                    return;
                } catch (Exception ignored) {
                }
            }
        }

        if (player.containsKey("monthlyPackageRank") && getString(player, "monthlyPackageRank").equals("SUPERSTAR")) {
            this.superstar = true;
            if (player.containsKey("monthlyRankColor")) {
                this.superstarColor = this.getColorCode(getString(player, "monthlyRankColor"));
            }

            if (player.containsKey("rankPlusColor")) {
                this.plusColor = this.getColorCode(getString(player, "rankPlusColor"));
            }
        } else {
            if (player.containsKey("newPackageRank")) {
                String newPackageRank = getString(player, "newPackageRank");
                if (!newPackageRank.equals("NONE") && !newPackageRank.isEmpty()) {
                    if (player.containsKey("rankPlusColor")) {
                        this.plusColor = this.getColorCode(getString(player, "rankPlusColor"));
                    }

                    try {
                        this.packageRank = HypixelRank.valueOf(newPackageRank);
                        return;
                    } catch (Exception ignored) {
                    }
                }
            }

            if (player.containsKey("packageRank")) {
                String oldPackageRank = getString(player, "packageRank");
                if (!oldPackageRank.equals("NONE") && !oldPackageRank.isEmpty()) {
                    if (player.containsKey("rankPlusColor")) {
                        this.plusColor = this.getColorCode(getString(player, "rankPlusColor"));
                    }

                    try {
                        this.packageRank = HypixelRank.valueOf(oldPackageRank);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    public String getColor() {
        if (this.specialRank != null) {
            return this.specialRank.getColor();
        } else if (this.superstar) {
            return this.superstarColor;
        } else {
            return this.packageRank != null ? this.packageRank.getColor() : "§7";
        }
    }

    public String getPrefix() {
        if (this.customPrefix != null) {
            return this.customPrefix;
        } else if (this.specialRank != null) {
            return this.specialRank.getPrefix();
        } else if (this.superstar) {
            return "y[MVPx++y]".replace("y", this.superstarColor).replace("x", this.plusColor);
        } else if (this.packageRank != null) {
            return this.packageRank.equals(HypixelRank.MVP_PLUS) ? this.packageRank.getPrefix().replace("x", this.plusColor) : this.packageRank.getPrefix();
        } else {
            return "§7";
        }
    }

    private static String getString(JsonObject player, String key) {
        return ((JsonPrimitive)player.get(key)).getContent();
    }

    private String getColorCode(String colorName) {
        return this.colorCodes.get(colorName);
    }

    public char getColorChar() {
        return '§';
    }

    public HashMap<String, String> getColorCodes() {
        return this.colorCodes;
    }

    public String getCustomPrefix() {
        return this.customPrefix;
    }

    public SpecialRank getSpecialRank() {
        return this.specialRank;
    }

    public boolean isSuperstar() {
        return this.superstar;
    }

    public HypixelRank getPackageRank() {
        return this.packageRank;
    }

    public String getSuperstarColor() {
        return this.superstarColor;
    }

    public String getPlusColor() {
        return this.plusColor;
    }
}
