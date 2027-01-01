package wtf.loam.mod.rule;

import kotlin.jvm.internal.Intrinsics;
import org.antlr.v4.runtime.BailErrorStrategy;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import wtf.loam.mod.rule.antlr.AddSubExprContext;
import wtf.loam.mod.rule.antlr.AndCondContext;
import wtf.loam.mod.rule.antlr.ComparisonCondContext;
import wtf.loam.mod.rule.antlr.CondContext;
import wtf.loam.mod.rule.antlr.ExprContext;
import wtf.loam.mod.rule.antlr.IdExprContext;
import wtf.loam.mod.rule.antlr.MulDivExprContext;
import wtf.loam.mod.rule.antlr.NumExprContext;
import wtf.loam.mod.rule.antlr.OrCondContext;
import wtf.loam.mod.rule.antlr.ParenCondContext;
import wtf.loam.mod.rule.antlr.ParenExprContext;
import wtf.loam.mod.rule.antlr.RuleLexer;
import wtf.loam.mod.rule.antlr.RuleParser;

/** Turns the text of a colour rule into a {@link Condition}. */
public final class RuleVisitor {
    private static final NumberSource visitExpr(ExprContext exprContext, ParseContext parseContext) {
        if (exprContext instanceof MulDivExprContext) {
            MulDivExprContext mulDiv = (MulDivExprContext)exprContext;
            NumberSource left = visitExpr(mulDiv.left, parseContext);
            NumberSource right = visitExpr(mulDiv.right, parseContext);
            return new ArithmeticSource(left, right, Intrinsics.areEqual(mulDiv.op.getText(), "*") ? ArithmeticOp.TIMES : ArithmeticOp.DIVIDE);
        } else if (exprContext instanceof AddSubExprContext) {
            AddSubExprContext addSub = (AddSubExprContext)exprContext;
            NumberSource left = visitExpr(addSub.left, parseContext);
            NumberSource right = visitExpr(addSub.right, parseContext);
            return new ArithmeticSource(left, right, Intrinsics.areEqual(addSub.op.getText(), "+") ? ArithmeticOp.PLUS : ArithmeticOp.MINUS);
        } else if (exprContext instanceof NumExprContext) {
            return new ConstantSource(Double.parseDouble(((NumExprContext)exprContext).num.getText()));
        } else if (exprContext instanceof IdExprContext) {
            return new ColumnSource(((IdExprContext)exprContext).id.getText(), parseContext.getColumns());
        } else if (exprContext instanceof ParenExprContext) {
            return visitExpr(((ParenExprContext)exprContext).expr(), parseContext);
        } else {
            throw new UnsupportedOperationException();
        }
    }

    private static final Condition visitCond(CondContext condContext, ParseContext parseContext) {
        if (condContext instanceof ComparisonCondContext) {
            ComparisonCondContext comparison = (ComparisonCondContext)condContext;
            NumberSource left = visitExpr(comparison.left, parseContext);
            NumberSource right = visitExpr(comparison.right, parseContext);
            String operator = comparison.op.getText();
            ComparisonOp comparisonOp;
            if (operator != null) {
                switch (operator) {
                    case "<":
                        comparisonOp = ComparisonOp.LESS_THAN;
                        break;
                    case ">":
                        comparisonOp = ComparisonOp.GREATER_THAN;
                        break;
                    case "!=":
                        comparisonOp = ComparisonOp.NOT_EQUALS;
                        break;
                    case "<=":
                        comparisonOp = ComparisonOp.LESS_EQUALS;
                        break;
                    case ">=":
                        comparisonOp = ComparisonOp.GREATER_EQUALS;
                        break;
                    default:
                        comparisonOp = ComparisonOp.EQUALS;
                }
            } else {
                comparisonOp = ComparisonOp.EQUALS;
            }

            return new ComparisonCondition(left, right, comparisonOp);
        } else if (condContext instanceof AndCondContext) {
            AndCondContext and = (AndCondContext)condContext;
            return new LogicalCondition(visitCond(and.left, parseContext), visitCond(and.right, parseContext), LogicalOp.AND);
        } else if (condContext instanceof OrCondContext) {
            OrCondContext or = (OrCondContext)condContext;
            return new LogicalCondition(visitCond(or.left, parseContext), visitCond(or.right, parseContext), LogicalOp.OR);
        } else if (condContext instanceof ParenCondContext) {
            return visitCond(((ParenCondContext)condContext).cond(), parseContext);
        } else {
            throw new UnsupportedOperationException();
        }
    }

    public static final Condition parseRule(String rule, ParseContext parseContext) {
        RuleLexer ruleLexer = new RuleLexer(CharStreams.fromString(rule));
        CommonTokenStream commonTokenStream = new CommonTokenStream(ruleLexer);
        RuleParser ruleParser = new RuleParser(commonTokenStream);
        ruleParser.setErrorHandler(new BailErrorStrategy());
        ruleLexer.removeErrorListeners();
        ruleParser.removeErrorListeners();
        return visitCond(ruleParser.singleCond().cond(), parseContext);
    }
}
