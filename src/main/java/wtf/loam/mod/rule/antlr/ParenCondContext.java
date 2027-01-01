package wtf.loam.mod.rule.antlr;

/** ( cond ) */
public class ParenCondContext extends CondContext {
    public CondContext cond() {
        return this.getRuleContext(CondContext.class, 0);
    }

    public ParenCondContext(CondContext condContext) {
        this.copyFrom(condContext);
    }
}
