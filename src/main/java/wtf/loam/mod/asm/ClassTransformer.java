package wtf.loam.mod.asm;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.util.CheckClassAdapter;
import wtf.loam.mod.platform.PlatformType;
import wtf.loam.mod.util.BuildInfoLoader;

/** Applies the registered {@link ClassHook}s to the classes the game loads; each client has its own subclass. */
public abstract class ClassTransformer {
    private final PlatformType client;
    private final HashMap<String, List<ClassHook>> hooksByClass;

    public ClassTransformer(PlatformType client) {
        this.client = client;
        this.hooksByClass = new HashMap<>();

        for (ClassHook classHook : HookRegistry.hooks) {
            this.registerHook(classHook);
        }
    }

    public final PlatformType getClient() {
        return this.client;
    }

    public final void registerHook(ClassHook hook) {
        for (Entry<String, EnumSet<PlatformType>> entry : hook.getTargets().entrySet()) {
            String target = entry.getKey();
            if (entry.getValue().contains(this.client)) {
                this.hooksByClass.computeIfAbsent(target, it -> new ArrayList<>()).add(hook);
            }
        }
    }

    public final Set<String> getTargetClasses() {
        return this.hooksByClass.keySet();
    }

    private final boolean needsExpandedFrames(ClassReader classReader, List<ClassHook> hooks) {
        boolean expanded = false;
        boolean compressed = false;

        for (ClassHook classHook : hooks) {
            switch (classHook.getFrameMode(classReader, this.client)) {
                case Expanded:
                    expanded = true;
                    break;
                case Compressed:
                    compressed = true;
            }
        }

        if (expanded && compressed) {
            throw new IllegalStateException("conflicting frame expansion rules".toString());
        } else {
            return expanded;
        }
    }

    /** Returns the patched class, or null when no hook targets it. */
    public final byte[] transformClass(String internalName, byte[] bytes) {
        List<ClassHook> hooks = this.hooksByClass.get(internalName);
        if (hooks == null || hooks.isEmpty()) {
            return null;
        }

        ClassReader classReader = new ClassReader(bytes);
        int parsingOptions = this.needsExpandedFrames(classReader, hooks) ? ClassReader.EXPAND_FRAMES : 0;
        ClassNode classNode = new ClassNode();
        classReader.accept(classNode, parsingOptions);

        for (ClassHook classHook : hooks) {
            classHook.transform(classNode, this.client);
        }

        ClassWriter classWriter = new ClassWriter(classReader, ClassWriter.COMPUTE_MAXS);
        classNode.accept(BuildInfoLoader.getBuildInfo().isDevelop() ? new CheckClassAdapter(classWriter) : classWriter);
        return classWriter.toByteArray();
    }
}
