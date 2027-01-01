package wtf.loam.mod.rule;

import kotlin.NoWhenBranchMatchedException;

/** Compares two numbers; false when one of them has no value. */
public final class ComparisonCondition implements Condition {
    private final NumberSource left;
    private final NumberSource right;
    private final ComparisonOp op;

    public ComparisonCondition(NumberSource left, NumberSource right, ComparisonOp op) {
        this.left = left;
        this.right = right;
        this.op = op;
    }

    public final NumberSource getLeft() {
        return this.left;
    }

    public final NumberSource getRight() {
        return this.right;
    }

    public final ComparisonOp getOp() {
        return this.op;
    }

    @Override
    public boolean evaluate(EvaluationContext context) {
        Double leftValue = this.left.evaluate(context);
        if (leftValue == null) {
            return false;
        }

        Double rightValue = this.right.evaluate(context);
        if (rightValue == null) {
            return false;
        }

        double rightNumber = rightValue;
        switch (this.op) {
            case EQUALS:
                return leftValue == rightNumber;
            case NOT_EQUALS:
                return leftValue != rightNumber;
            case LESS_THAN:
                return leftValue < rightNumber;
            case LESS_EQUALS:
                return leftValue <= rightNumber;
            case GREATER_THAN:
                return leftValue > rightNumber;
            case GREATER_EQUALS:
                return leftValue >= rightNumber;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }
}
