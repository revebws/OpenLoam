package wtf.loam.mod.asm;

import java.util.EnumSet;
import kotlin.Unit;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches FontRenderer.renderString to support {@code <#rrggbb>} colour codes in the text, see {@link HexColorParser}. */
public final class FontRendererHexHook extends ClassHook {
    public FontRendererHexHook() {
        super(EnumSet.of(PlatformType.Forge), "net/minecraft/client/gui/FontRenderer");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // renderString(text, x, y, color, dropShadow)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_180455_b(Ljava/lang/String;FFIZ)I"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.aload(1);
            asm.iload(4);
            asm.invokeStatic(Type.getInternalName(HexColorParser.class), "getHexColour", "(Ljava/lang/String;I)I");
            asm.istore(4);
            asm.aload(1);
            asm.invokeStatic(Type.getInternalName(HexColorParser.class), "cleanString", "(Ljava/lang/String;)Ljava/lang/String;");
            asm.astore(1);
            return Unit.INSTANCE;
        }));
    }
}
