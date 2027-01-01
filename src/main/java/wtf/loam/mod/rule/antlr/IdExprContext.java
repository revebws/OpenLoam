package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

/** ID: the name of a column. */
public class IdExprContext extends ExprContext {
    public Token id;

    public TerminalNode ID() {
        return this.getToken(RuleParser.ID, 0);
    }

    public IdExprContext(ExprContext exprContext) {
        this.copyFrom(exprContext);
    }
}
