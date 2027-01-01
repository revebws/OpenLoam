package wtf.loam.mod.rule;

import kotlin.NoWhenBranchMatchedException;

/** Combines two conditions with "and" or "or". */
public final class LogicalCondition implements Condition {
    private final Condition left;
    private final Condition right;
    private final LogicalOp op;

    public LogicalCondition(Condition left, Condition right, LogicalOp op) {
        this.left = left;
        this.right = right;
        this.op = op;
    }

    public final Condition getLeft() {
        return this.left;
    }

    public final Condition getRight() {
        return this.right;
    }

    public final LogicalOp getOp() {
        return this.op;
    }

    @Override
    public boolean evaluate(EvaluationContext context) {
        switch (this.op) {
            case AND:
                return this.left.evaluate(context) && this.right.evaluate(context);
            case OR:
                return this.left.evaluate(context) || this.right.evaluate(context);
            default:
                throw new NoWhenBranchMatchedException();
        }
    }
}
