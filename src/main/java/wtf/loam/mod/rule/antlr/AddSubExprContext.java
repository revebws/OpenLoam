package wtf.loam.mod.rule.antlr;

import java.util.List;
import org.antlr.v4.runtime.Token;

/** expr (+ | -) expr */
public class AddSubExprContext extends ExprContext {
    public ExprContext left;
    public Token op;
    public ExprContext right;

    public List<ExprContext> expr() {
        return this.getRuleContexts(ExprContext.class);
    }

    public ExprContext expr(int i) {
        return this.getRuleContext(ExprContext.class, i);
    }

    public AddSubExprContext(ExprContext exprContext) {
        this.copyFrom(exprContext);
    }
}
