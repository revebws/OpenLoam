package wtf.loam.mod.asm;

import java.util.EnumSet;
import kotlin.Unit;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.MethodNode;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.SrgNames;

/** Patches FontRenderer.renderString: the text colour goes through {@link FontRendererCallbacks#getNewColor}. */
public final class FontRendererColorHook extends ClassHook {
    public FontRendererColorHook() {
        super(EnumSet.of(PlatformType.Forge, PlatformType.Lunar), "net/minecraft/client/gui/FontRenderer");
    }

    @Override
    public void transform(ClassNode cn, PlatformType client) {
        // renderString(text, x, y, color, dropShadow)
        MethodNode methodNode = AsmDsl.findMethod(cn, SrgNames.map("func_180455_b(Ljava/lang/String;FFIZ)I"));
        methodNode.instructions.insert(AsmDsl.buildInsns(asm -> {
            asm.iload(4);
            asm.invokeStatic(Type.getInternalName(FontRendererCallbacks.class), "getNewColor", "(I)I");
            asm.istore(4);
            return Unit.INSTANCE;
        }));
    }
}
