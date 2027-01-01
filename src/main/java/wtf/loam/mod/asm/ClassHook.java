package wtf.loam.mod.asm;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.Grouping;
import kotlin.collections.MapsKt;
import kotlin.ranges.RangesKt;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import wtf.loam.mod.platform.PlatformType;

/**
 * A bytecode patch of one or more classes, for some of the supported clients. The injected code calls static {@code onXxx} methods
 * of the hook by name.
 */
public abstract class ClassHook implements Opcodes {
    private final Map<String, EnumSet<PlatformType>> targets;

    public ClassHook(Map<String, EnumSet<PlatformType>> targets) {
        this.targets = targets;
    }

    public final Map<String, EnumSet<PlatformType>> getTargets() {
        return this.targets;
    }

    public ClassHook(String... targets) {
        this(EnumSet.allOf(PlatformType.class), Arrays.copyOf(targets, targets.length));
    }

    public ClassHook(PlatformType client, String... targets) {
        this(EnumSet.of(client), Arrays.copyOf(targets, targets.length));
    }

    public ClassHook(EnumSet<PlatformType> clients, String... targets) {
        this(sameClients(clients, targets));
    }

    private static Map<String, EnumSet<PlatformType>> sameClients(EnumSet<PlatformType> clients, String[] targets) {
        Map<String, EnumSet<PlatformType>> clientsByTarget = new LinkedHashMap<>(RangesKt.coerceAtLeast(MapsKt.mapCapacity(targets.length), 16));
        for (String target : targets) {
            clientsByTarget.put(target, clients);
        }

        return clientsByTarget;
    }

    public ClassHook(Pair<String, EnumSet<PlatformType>>... pairs) {
        this(groupClients(pairs));
    }

    private static Map<String, EnumSet<PlatformType>> groupClients(Pair<String, EnumSet<PlatformType>>[] pairs) {
        Grouping<Pair<String, EnumSet<PlatformType>>, ?> grouping = new PairKeyGrouping(pairs);
        Map<Object, EnumSet<PlatformType>> clientsByTarget = new LinkedHashMap<>();
        Iterator<Pair<String, EnumSet<PlatformType>>> iterator = grouping.sourceIterator();

        while (iterator.hasNext()) {
            Pair<String, EnumSet<PlatformType>> pair = iterator.next();
            Object target = grouping.keyOf(pair);
            EnumSet<PlatformType> known = clientsByTarget.get(target);
            EnumSet<PlatformType> clients = known == null && !clientsByTarget.containsKey(target) ? EnumSet.noneOf(PlatformType.class) : known;
            clients.addAll(pair.component2());
            clientsByTarget.put(target, clients);
        }

        return (Map)clientsByTarget;
    }

    public ClassHook(Pair<String, PlatformType>[] pairs, Unit voidValue) {
        this(groupSingleClients(pairs));
    }

    private static Map<String, EnumSet<PlatformType>> groupSingleClients(Pair<String, PlatformType>[] pairs) {
        Grouping<Pair<String, PlatformType>, ?> grouping = new PairKeyGrouping(pairs);
        Map<Object, EnumSet<PlatformType>> clientsByTarget = new LinkedHashMap<>();
        Iterator<Pair<String, PlatformType>> iterator = grouping.sourceIterator();

        while (iterator.hasNext()) {
            Pair<String, PlatformType> pair = iterator.next();
            Object target = grouping.keyOf(pair);
            EnumSet<PlatformType> known = clientsByTarget.get(target);
            EnumSet<PlatformType> clients = known == null && !clientsByTarget.containsKey(target) ? EnumSet.noneOf(PlatformType.class) : known;
            ((EnumSet)clients).add(pair.component2());
            clientsByTarget.put(target, clients);
        }

        return (Map)clientsByTarget;
    }

    public abstract void transform(ClassNode classNode, PlatformType platformType);

    public FrameMode getFrameMode(ClassReader cr, PlatformType client) {
        return FrameMode.Compressed;
    }

    protected final String getCallbackOwner() {
        return Type.getInternalName(this.getClass());
    }
}
