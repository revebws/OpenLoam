package wtf.loam.mod.asm;

import java.util.ArrayList;
import java.util.Iterator;
import kotlin.Unit;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import wtf.loam.mod.LoamMod;
import wtf.loam.mod.event.ScoreboardEvent;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches GuiIngame.renderScoreboard: the sidebar lines go through a {@link ScoreboardEvent} before they are measured and drawn. */
public final class GuiIngameHook extends ClassHook {
    public static final GuiIngameHook.Companion companion = new GuiIngameHook.Companion();

    public GuiIngameHook() {
        super("net/minecraft/client/gui/GuiIngame");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // renderScoreboard
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_180475_a(Lnet/minecraft/scoreboard/ScoreObjective;Lnet/minecraft/client/gui/ScaledResolution;)V"));
        // FontRenderer.getStringWidth
        MethodInsnNode firstWidthCall = AsmDsl.findFirstCall(methodNode, SrgNames.map("net/minecraft/client/gui/FontRenderer.func_78256_a(Ljava/lang/String;)I"));
        // Scoreboard.getSortedScores
        AbstractInsnNode sortedScoresCall = AsmDsl.findFirstCall(
            methodNode, SrgNames.map("net/minecraft/scoreboard/Scoreboard.func_96534_i(Lnet/minecraft/scoreboard/ScoreObjective;)Ljava/util/Collection;")
        );
        Sequence<AbstractInsnNode> following = SequencesKt.take(SequencesKt.generateSequence(sortedScoresCall.getNext(), NextInsn.INSTANCE), 1);
        Iterator<AbstractInsnNode> varInsns = SequencesKt.filter(following, IsVarInsn.INSTANCE).iterator();
        VarInsnNode storeScores = null;

        while (varInsns.hasNext()) {
            VarInsnNode insn = (VarInsnNode)varInsns.next();
            if (insn.getOpcode() == ASTORE) {
                storeScores = insn;
                break;
            }
        }

        int scoresVar = storeScores.var;
        methodNode.instructions
            .insertBefore(
                firstWidthCall,
                AsmDsl.buildInsns(
                    asm -> {
                        asm.aload(1);
                        asm.aload(scoresVar);
                        asm.invokeStatic(
                            Type.getInternalName(GuiIngameHook.class),
                            "onScoreboardLines",
                            "(Lnet/minecraft/scoreboard/ScoreObjective;Ljava/util/ArrayList;)Ljava/util/ArrayList;"
                        );
                        asm.astore(scoresVar);
                        return Unit.INSTANCE;
                    }
                )
            );
    }

    public static final ArrayList<Score> onScoreboardLines(ScoreObjective objective, ArrayList<Score> lines) {
        return companion.onScoreboardLines(objective, lines);
    }

    public static final class Companion {
        Companion() {
        }

        public final ArrayList<Score> onScoreboardLines(ScoreObjective objective, ArrayList<Score> lines) {
            ScoreboardEvent event = new ScoreboardEvent(objective.getScoreboard(), objective, lines);
            LoamMod.INSTANCE.getEventBus().post(event);
            return event.getLines();
        }
    }
}
