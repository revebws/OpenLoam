package wtf.loam.mod.rule.antlr;

import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

/** ID alone as a condition. */
public class IdCondContext extends CondContext {
    public Token id;

    public TerminalNode ID() {
        return this.getToken(RuleParser.ID, 0);
    }

    public IdCondContext(CondContext condContext) {
        this.copyFrom(condContext);
    }
}
