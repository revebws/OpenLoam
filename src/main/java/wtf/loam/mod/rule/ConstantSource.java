package wtf.loam.mod.rule;

/** Number written in the rule. */
public final class ConstantSource implements NumberSource {
    private final double value;

    public ConstantSource(double value) {
        this.value = value;
    }

    public final double getValue() {
        return this.value;
    }

    @Override
    public Double evaluate(EvaluationContext context) {
        return this.value;
    }
}
