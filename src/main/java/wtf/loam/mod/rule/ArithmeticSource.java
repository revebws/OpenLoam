package wtf.loam.mod.rule;

import kotlin.NoWhenBranchMatchedException;

/** Arithmetic operation on two numbers; has no value when one of them has none. */
public final class ArithmeticSource implements NumberSource {
    private final NumberSource left;
    private final NumberSource right;
    private final ArithmeticOp op;

    public ArithmeticSource(NumberSource left, NumberSource right, ArithmeticOp op) {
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

    public final ArithmeticOp getOp() {
        return this.op;
    }

    @Override
    public Double evaluate(EvaluationContext context) {
        Double leftValue = this.left.evaluate(context);
        if (leftValue == null) {
            return null;
        }

        Double rightValue = this.right.evaluate(context);
        if (rightValue == null) {
            return null;
        }

        switch (this.op) {
            case PLUS:
                return leftValue + rightValue;
            case MINUS:
                return leftValue - rightValue;
            case TIMES:
                return leftValue * rightValue;
            case DIVIDE:
                return leftValue / rightValue;
            default:
                throw new NoWhenBranchMatchedException();
        }
    }
}
