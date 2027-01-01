package wtf.loam.mod.rule;

/** Condition of a colour rule. */
public interface Condition {
    boolean evaluate(EvaluationContext context);
}
