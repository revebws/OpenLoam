package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.ParserRuleContext;

/** A condition; the subclasses are its labelled alternatives. */
public class CondContext extends ParserRuleContext {
    public CondContext(ParserRuleContext parent, int invokingState) {
        super(parent, invokingState);
    }

    @Override
    public int getRuleIndex() {
        return RuleParser.RULE_cond;
    }

    public CondContext() {
    }

    public void copyFrom(CondContext condContext) {
        super.copyFrom(condContext);
    }
}
