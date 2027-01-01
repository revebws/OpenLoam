package wtf.loam.mod.asm;

import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.analysis.Analyzer;
import org.objectweb.asm.tree.analysis.BasicInterpreter;
import org.objectweb.asm.tree.analysis.BasicValue;
import org.objectweb.asm.tree.analysis.Frame;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.KotlinCompat;
import wtf.loam.mod.util.SrgNames;

/**
 * Patches the method that draws the scoreboard score under the name of a player (RenderPlayer.renderOffsetLivingLabel in Forge, its
 * replacement in Lunar), so that {@link FontRendererCallbacks} can change the colour of that text.
 */
public final class RenderPlayerScoreHook extends ClassHook {
    private final String abstractClientPlayerClass = "net/minecraft/client/entity/AbstractClientPlayer";
    private final String entityLivingBaseClass = "net/minecraft/entity/EntityLivingBase";
    // Score.getScorePoints
    private final String getScorePointsCall = SrgNames.map("net/minecraft/scoreboard/Score.func_96652_c()I");

    public RenderPlayerScoreHook() {
        super(
            new Pair[]{
                TuplesKt.to("net/minecraft/client/renderer/entity/RendererLivingEntity", PlatformType.Lunar),
                TuplesKt.to("net/minecraft/client/renderer/entity/RenderPlayer", PlatformType.Forge)
            },
            Unit.INSTANCE
        );
    }

    public final void hookScoreRendering(ClassNode cn, String method) {
        try {
            MethodNode methodNode = AsmDsl.findMethod(cn, method);
            if (!ArraysKt.contains(new String[]{this.abstractClientPlayerClass, this.entityLivingBaseClass}, ArraysKt.first(AsmDsl.getArgumentTypes(methodNode)).getInternalName())) {
                throw new IllegalStateException("Check failed.");
            }

            IndexedValue<AbstractInsnNode> scoreCall = null;
            boolean found = false;

            for (IndexedValue<AbstractInsnNode> indexedInsn : CollectionsKt.withIndex(AsmDsl.each(methodNode.instructions))) {
                AbstractInsnNode insn = indexedInsn.component2();
                if (insn instanceof MethodInsnNode && AsmDsl.isCallTo((MethodInsnNode)insn, this.getScorePointsCall)) {
                    if (found) {
                        throw new IllegalArgumentException("Collection contains more than one matching element.");
                    }

                    scoreCall = indexedInsn;
                    found = true;
                }
            }

            if (!found) {
                throw new NoSuchElementException("Collection contains no element matching the predicate.");
            }

            int index = scoreCall.component1();
            AbstractInsnNode scoreInsn = scoreCall.component2();
            methodNode.instructions.insert(scoreInsn, AsmDsl.buildInsns(asm -> {
                asm.dup();
                asm.aload(1);
                asm.swap();
                asm.invokeStatic(Type.getInternalName(FontRendererCallbacks.class), "onRenderScorePre", "(L" + this.entityLivingBaseClass + ";I)V");
                return Unit.INSTANCE;
            }));
            // the text is drawn once the operand stack is empty again
            Analyzer<BasicValue> analyzer = new Analyzer<>(new BasicInterpreter());
            Frame<BasicValue>[] frames = analyzer.analyze(cn.name, methodNode);

            while (frames[index].getStackSize() > 0) {
                index++;
            }

            methodNode.instructions.insertBefore(methodNode.instructions.get(index), AsmDsl.buildInsns(asm -> {
                asm.invokeStatic(Type.getInternalName(FontRendererCallbacks.class), "onRenderScorePost", "()V");
                return Unit.INSTANCE;
            }));
        } catch (Exception checked) {
            throw KotlinCompat.rethrow(checked);
        }
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        if (client == PlatformType.Lunar) {
            this.hookScoreRendering(cn, "impl$renderLivingLabel(L" + this.entityLivingBaseClass + ";Lcom/moonsworth/lunar/lib/adventure/text/TextComponent;DDDIZ)D");
        } else {
            // renderOffsetLivingLabel
            this.hookScoreRendering(cn, SrgNames.map("func_177069_a(Lnet/minecraft/client/entity/AbstractClientPlayer;DDDLjava/lang/String;FD)V"));
        }
    }
}
