package wtf.loam.mod.config;

import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.FilesKt;
import kotlin.text.Charsets;
import kotlinx.serialization.json.Json;
import kotlinx.serialization.json.JsonArray;
import kotlinx.serialization.json.JsonElement;
import kotlinx.serialization.json.JsonElementBuildersKt;
import kotlinx.serialization.json.JsonElementKt;
import kotlinx.serialization.json.JsonKt;
import kotlinx.serialization.json.JsonObject;
import kotlinx.serialization.json.JsonObjectBuilder;
import kotlinx.serialization.json.JsonPrimitive;
import wtf.loam.mod.util.KotlinCompat;

/** Reads and writes a config as JSON. */
public final class ConfigStore {
    public static final ConfigStore INSTANCE = new ConfigStore();
    private static final Json json = JsonKt.Json(Json.Default, builder -> {
        builder.setPrettyPrint(true);
        return Unit.INSTANCE;
    });

    private ConfigStore() {
    }

    public final ConfigSaveResult save(ConfigSpec spec) {
        String contents = json.encodeToString(JsonObject.Companion.serializer(), this.toJson(spec));
        Path file = spec.getFile().toPath();
        // write to a temporary file first, so that a crash cannot leave a truncated config
        Path temporaryFile = file.resolveSibling(file.getFileName() + ".tmp");

        Object result;
        try {
            Path directory = file.getParent();
            if (directory != null) {
                Files.createDirectories(directory);
            }

            Files.write(temporaryFile, contents.getBytes(Charsets.UTF_8));

            Path moved;
            try {
                moved = Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                moved = Files.move(temporaryFile, file, StandardCopyOption.REPLACE_EXISTING);
            }

            result = moved;
        } catch (Throwable throwable) {
            result = ResultKt.createFailure(throwable);
        }

        Throwable cause = KotlinCompat.exceptionOrNull(result);
        return cause == null ? ConfigSaved.INSTANCE : new ConfigSaveFailed(cause);
    }

    public final ConfigLoadResult load(ConfigSpec spec) {
        if (!spec.getFile().isFile()) {
            return ConfigMissing.INSTANCE;
        }

        Object result;
        try {
            result = json.parseToJsonElement(FilesKt.readText(spec.getFile(), Charsets.UTF_8));
        } catch (Throwable throwable) {
            result = ResultKt.createFailure(throwable);
        }

        Throwable cause = KotlinCompat.exceptionOrNull(result);
        if (cause != null) {
            return new ConfigUnreadable(cause);
        }

        JsonObject root = (JsonObject)result;
        Object categories = root.get((Object)"categories");
        JsonObject categoriesObject = categories instanceof JsonObject ? (JsonObject)categories : null;
        if (categoriesObject == null) {
            categoriesObject = new JsonObject(MapsKt.emptyMap());
        }

        this.readCategories(spec, categoriesObject);
        Object gui = root.get((Object)"gui");
        this.readUiState(spec, gui instanceof JsonObject ? (JsonObject)gui : null);
        return ConfigLoaded.INSTANCE;
    }

    private final JsonObject toJson(ConfigSpec spec) {
        JsonObjectBuilder root = new JsonObjectBuilder();
        JsonElementBuildersKt.put(root, "version", spec.getVersion());
        JsonObjectBuilder categories = new JsonObjectBuilder();

        for (Category category : spec.getCategories()) {
            String categoryId = category.getId();
            JsonObjectBuilder groups = new JsonObjectBuilder();

            for (OptionGroup group : category.getGroups()) {
                String groupId = group.getId();
                JsonObjectBuilder options = new JsonObjectBuilder();

                for (Option<?> option : group.getOptions()) {
                    options.put(option.getId(), option.toJson());
                }

                groups.put(groupId, options.build());
            }

            categories.put(categoryId, groups.build());
        }

        root.put("categories", categories.build());
        JsonObjectBuilder gui = new JsonObjectBuilder();
        String selectedCategory = spec.getUiState().getSelectedCategory();
        if (selectedCategory != null) {
            JsonElementBuildersKt.put(gui, "selectedCategory", selectedCategory);
        }

        Iterable<String> collapsedGroups = spec.getUiState().getCollapsedGroups();
        List<JsonElement> collapsedElements = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(collapsedGroups, 10));

        for (String groupKey : collapsedGroups) {
            collapsedElements.add(JsonElementKt.JsonPrimitive(groupKey));
        }

        gui.put("collapsedGroups", new JsonArray(collapsedElements));
        root.put("gui", gui.build());
        return root.build();
    }

    private final void readCategories(ConfigSpec spec, JsonObject categories) {
        for (Category category : spec.getCategories()) {
            Object categoryElement = categories.get((Object)category.getId());
            JsonObject groups = categoryElement instanceof JsonObject ? (JsonObject)categoryElement : null;
            if ((categoryElement instanceof JsonObject ? categoryElement : null) == null) {
                continue;
            }

            for (OptionGroup group : category.getGroups()) {
                Object groupElement = groups.get((Object)group.getId());
                JsonObject options = groupElement instanceof JsonObject ? (JsonObject)groupElement : null;
                if ((groupElement instanceof JsonObject ? groupElement : null) != null) {
                    for (Option<?> option : group.getOptions()) {
                        JsonElement value = options.get((Object)option.getId());
                        if (value != null) {
                            INSTANCE.readOption(option, value);
                        }
                    }
                }
            }
        }
    }

    private final void readUiState(ConfigSpec spec, JsonObject gui) {
        if (gui == null) {
            return;
        }

        List<Category> categories = spec.getCategories();
        List<String> categoryIds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(categories, 10));

        for (Category category : categories) {
            categoryIds.add(category.getId());
        }

        Set<String> knownCategories = CollectionsKt.toSet(categoryIds);
        categories = spec.getCategories();
        List<String> groupKeys = new ArrayList<>();

        for (Category category : categories) {
            List<OptionGroup> groups = category.getGroups();
            List<String> keys = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(groups, 10));

            for (OptionGroup group : groups) {
                keys.add(category.getId() + '/' + group.getId());
            }

            CollectionsKt.addAll(groupKeys, keys);
        }

        Set<String> knownGroups = CollectionsKt.toSet(groupKeys);
        Object selectedElement = gui.get((Object)"selectedCategory");
        JsonPrimitive selectedPrimitive = selectedElement instanceof JsonPrimitive ? (JsonPrimitive)selectedElement : null;
        String selectedCategory = (selectedElement instanceof JsonPrimitive ? selectedElement : null) != null ? JsonElementKt.getContentOrNull(selectedPrimitive) : null;
        if (selectedCategory != null && !knownCategories.contains(selectedCategory)) {
            selectedCategory = null;
        }

        Object collapsedElement = gui.get((Object)"collapsedGroups");
        List<JsonElement> savedElements = collapsedElement instanceof JsonArray ? (JsonArray)collapsedElement : null;
        if ((collapsedElement instanceof JsonArray ? collapsedElement : null) == null) {
            savedElements = CollectionsKt.emptyList();
        }

        List<String> savedGroups = new ArrayList<>();

        for (JsonElement element : savedElements) {
            JsonPrimitive primitive = element instanceof JsonPrimitive ? (JsonPrimitive)element : null;
            String groupKey = primitive != null ? JsonElementKt.getContentOrNull(primitive) : null;
            if (groupKey != null) {
                savedGroups.add(groupKey);
            }
        }

        List<String> collapsedGroups = new ArrayList<>();

        for (String groupKey : savedGroups) {
            if (knownGroups.contains(groupKey)) {
                collapsedGroups.add(groupKey);
            }
        }

        spec.getUiState().restore(selectedCategory, collapsedGroups);
    }

    private final <T> void readOption(Option<T> option, JsonElement json) {
        T value = option.fromJson(json);
        if (value != null) {
            option.set(value);
        }
    }
}
