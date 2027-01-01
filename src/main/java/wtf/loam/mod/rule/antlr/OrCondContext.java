package wtf.loam.mod.rule.antlr;

import java.util.List;

/** cond || cond */
public class OrCondContext extends CondContext {
    public CondContext left;
    public CondContext right;

    public List<CondContext> cond() {
        return this.getRuleContexts(CondContext.class);
    }

    public CondContext cond(int i) {
        return this.getRuleContext(CondContext.class, i);
    }

    public OrCondContext(CondContext condContext) {
        this.copyFrom(condContext);
    }
}
