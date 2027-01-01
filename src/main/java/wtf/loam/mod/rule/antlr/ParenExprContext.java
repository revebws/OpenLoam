package wtf.loam.mod.rule.antlr;

/** ( expr ) */
public class ParenExprContext extends ExprContext {
    public ExprContext expr() {
        return this.getRuleContext(ExprContext.class, 0);
    }

    public ParenExprContext(ExprContext exprContext) {
        this.copyFrom(exprContext);
    }
}
