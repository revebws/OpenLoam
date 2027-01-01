package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.ParserRuleContext;

/** A numeric expression; the subclasses are its labelled alternatives. */
public class ExprContext extends ParserRuleContext {
    public ExprContext(ParserRuleContext parent, int invokingState) {
        super(parent, invokingState);
    }

    @Override
    public int getRuleIndex() {
        return RuleParser.RULE_expr;
    }

    public ExprContext() {
    }

    public void copyFrom(ExprContext exprContext) {
        super.copyFrom(exprContext);
    }
}
