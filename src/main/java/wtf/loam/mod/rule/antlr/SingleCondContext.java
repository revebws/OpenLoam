package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.TerminalNode;

/** Entry rule: cond EOF. */
public class SingleCondContext extends ParserRuleContext {
    public CondContext cond() {
        return this.getRuleContext(CondContext.class, 0);
    }

    public TerminalNode EOF() {
        return this.getToken(RuleParser.EOF, 0);
    }

    public SingleCondContext(ParserRuleContext parent, int invokingState) {
        super(parent, invokingState);
    }

    @Override
    public int getRuleIndex() {
        return RuleParser.RULE_singleCond;
    }
}
