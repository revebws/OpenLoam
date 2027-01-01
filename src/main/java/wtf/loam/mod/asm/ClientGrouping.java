package wtf.loam.mod.asm;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import kotlin.Pair;
import kotlin.Unit;
import kotlin.collections.Grouping;
import kotlin.jvm.functions.Function2;
import wtf.loam.mod.platform.PlatformType;

/** Generic form of the grouping done by the constructors of {@link ClassHook}. */
public final class ClientGrouping {
    private static final <T> Map<String, EnumSet<PlatformType>> groupClients(Pair<String, T>[] pairs, Function2<EnumSet<PlatformType>, T, Unit> addClients) {
        Grouping<Pair<String, T>, ?> grouping = new PairKeyGrouping(pairs);
        Map<Object, EnumSet<PlatformType>> clientsByTarget = new LinkedHashMap<>();
        Iterator<Pair<String, T>> iterator = grouping.sourceIterator();

        while (iterator.hasNext()) {
            Pair<String, T> pair = iterator.next();
            Object target = grouping.keyOf(pair);
            EnumSet<PlatformType> known = clientsByTarget.get(target);
            EnumSet<PlatformType> clients = known == null && !clientsByTarget.containsKey(target) ? EnumSet.noneOf(PlatformType.class) : known;
            addClients.invoke(clients, pair.component2());
            clientsByTarget.put(target, clients);
        }

        return (Map)clientsByTarget;
    }
}
