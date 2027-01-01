package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

/** NUM: a number. */
public class NumExprContext extends ExprContext {
    public Token num;

    public TerminalNode NUM() {
        return this.getToken(RuleParser.NUM, 0);
    }

    public NumExprContext(ExprContext exprContext) {
        this.copyFrom(exprContext);
    }
}
