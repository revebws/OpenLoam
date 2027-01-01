package wtf.loam.mod.config;

import java.io.File;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.collections.Grouping;
import kotlin.collections.GroupingKt;

/** Describes a config file: its version, location, categories and the saved state of the config screen. */
public abstract class ConfigSpec {
    private final int version;
    private final File file;
    private final UiState uiState;

    public ConfigSpec(int version, File file) {
        this.version = version;
        this.file = file;
        this.uiState = new UiState();
    }

    public final int getVersion() {
        return this.version;
    }

    public final File getFile() {
        return this.file;
    }

    public abstract List<Category> getCategories();

    public final UiState getUiState() {
        return this.uiState;
    }

    public final List<Option<?>> getOptions() {
        List<Category> categories = this.getCategories();
        List<OptionGroup> groups = new ArrayList<>();

        for (Category category : categories) {
            CollectionsKt.addAll(groups, category.getGroups());
        }

        List<Option<?>> options = new ArrayList<>();

        for (OptionGroup group : groups) {
            CollectionsKt.addAll(options, group.getOptions());
        }

        return options;
    }

    public final ConfigLoadResult load() {
        return ConfigStore.INSTANCE.load(this);
    }

    public final ConfigSaveResult save() {
        return ConfigStore.INSTANCE.save(this);
    }

    public final List<String> findDuplicateIds() {
        List<Category> categories = this.getCategories();
        List<String> categoryIds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(categories, 10));

        for (Category category : categories) {
            categoryIds.add(category.getId());
        }

        List<String> duplicateCategories = this.findDuplicates(categoryIds);
        categories = this.getCategories();
        List<String> duplicateGroups = new ArrayList<>();

        for (Category category : categories) {
            List<OptionGroup> groups = category.getGroups();
            List<String> groupIds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(groups, 10));

            for (OptionGroup group : groups) {
                groupIds.add(category.getId() + '/' + group.getId());
            }

            CollectionsKt.addAll(duplicateGroups, this.findDuplicates(groupIds));
        }

        categories = this.getCategories();
        List<String> duplicateOptions = new ArrayList<>();

        for (Category category : categories) {
            List<OptionGroup> groups = category.getGroups();
            List<String> duplicatesInCategory = new ArrayList<>();

            for (OptionGroup group : groups) {
                List<Option<?>> options = group.getOptions();
                List<String> optionIds = new ArrayList<>(CollectionsKt.collectionSizeOrDefault(options, 10));

                for (Option<?> option : options) {
                    optionIds.add(category.getId() + '/' + group.getId() + '/' + option.getId());
                }

                CollectionsKt.addAll(duplicatesInCategory, this.findDuplicates(optionIds));
            }

            CollectionsKt.addAll(duplicateOptions, duplicatesInCategory);
        }

        return CollectionsKt.plus(CollectionsKt.plus(duplicateCategories, duplicateGroups), duplicateOptions);
    }

    private final List<String> findDuplicates(List<String> ids) {
        final Iterable<String> source = ids;
        Map<String, Integer> counts = GroupingKt.eachCount(new Grouping() {
            @Override
            public Iterator sourceIterator() {
                return source.iterator();
            }

            @Override
            public Object keyOf(Object element) {
                return element;
            }
        });
        Map duplicates = new LinkedHashMap();

        for (Entry entry : counts.entrySet()) {
            if (((Number)entry.getValue()).intValue() > 1) {
                duplicates.put(entry.getKey(), entry.getValue());
            }
        }

        return CollectionsKt.toList(duplicates.keySet());
    }
}
