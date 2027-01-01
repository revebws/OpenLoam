package wtf.loam.mod.config;

/** A color used when a number is at most (LTE) or at least (GTE) a limit. */
public final class ColorConfigRule {
    private final RuleOp op;
    private final double number;
    private final int color;

    public ColorConfigRule(RuleOp op, double number, int color) {
        this.op = op;
        this.number = number;
        this.color = color;
    }

    public final RuleOp getOp() {
        return this.op;
    }

    public final double getNumber() {
        return this.number;
    }

    public final int getColor() {
        return this.color;
    }

    public final RuleOp component1() {
        return this.op;
    }

    public final double component2() {
        return this.number;
    }

    public final int component3() {
        return this.color;
    }

    public final ColorConfigRule copy(RuleOp op, double number, int color) {
        return new ColorConfigRule(op, number, color);
    }

    public static ColorConfigRule copyWithDefaults(ColorConfigRule colorConfigRule, RuleOp op, double number, int color, int mask, Object marker) {
        if ((mask & 1) != 0) {
            op = colorConfigRule.op;
        }

        if ((mask & 2) != 0) {
            number = colorConfigRule.number;
        }

        if ((mask & 4) != 0) {
            color = colorConfigRule.color;
        }

        return colorConfigRule.copy(op, number, color);
    }

    @Override
    public String toString() {
        return "ColorConfigRule(op=" + this.op + ", number=" + this.number + ", color=" + this.color + ')';
    }

    @Override
    public int hashCode() {
        return (this.op.hashCode() * 31 + Double.hashCode(this.number)) * 31 + Integer.hashCode(this.color);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof ColorConfigRule)) {
            return false;
        }

        ColorConfigRule colorConfigRule = (ColorConfigRule)other;
        return this.op == colorConfigRule.op
            && Double.compare(this.number, colorConfigRule.number) == 0
            && this.color == colorConfigRule.color;
    }
}
