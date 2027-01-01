package wtf.loam.mod.rule;

/** Numeric operand of a colour rule. */
public interface NumberSource {
    Double evaluate(EvaluationContext context);
}
