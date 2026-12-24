package com.quintonc.vs_sails.wind;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import com.quintonc.vs_sails.ValkyrienSails;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagFile;

import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Reads the dimension tags of data packs, which Minecraft 1.19.2 does not load itself.
 * <p>
 * Do not replace this with {@link net.minecraft.tags.TagLoader}: other mods treat its use as a reload of the game's
 * tags. KubeJS then drops the item tags it has, and recipes that use them end up with empty ingredients.
 */
final class DimensionTagReader {
    private static final String TAG_PATH = "tags/dimension";
    private static final String JSON_SUFFIX = ".json";

    private final Map<ResourceLocation, List<TagEntry>> entries = new HashMap<>();

    private DimensionTagReader() {
    }

    /** @return the dimensions in each tag */
    static Map<ResourceLocation, Collection<ResourceLocation>> read(ResourceManager resources) {
        DimensionTagReader reader = new DimensionTagReader();
        resources.listResourceStacks(TAG_PATH, id -> id.getPath().endsWith(JSON_SUFFIX)).forEach(reader::readTag);

        Map<ResourceLocation, Collection<ResourceLocation>> tags = new HashMap<>();
        for (ResourceLocation tagId : reader.entries.keySet()) {
            Set<ResourceLocation> dimensions = new HashSet<>();
            reader.collect(tagId, dimensions, new HashSet<>());
            tags.put(tagId, dimensions);
        }
        return tags;
    }

    private void readTag(ResourceLocation fileId, List<Resource> stack) {
        String path = fileId.getPath();
        ResourceLocation tagId = new ResourceLocation(
                fileId.getNamespace(),
                path.substring(TAG_PATH.length() + 1, path.length() - JSON_SUFFIX.length())
        );
        List<TagEntry> tagEntries = entries.computeIfAbsent(tagId, id -> new ArrayList<>());

        // From the lowest to the highest data pack
        for (Resource resource : stack) {
            try (Reader reader = resource.openAsReader()) {
                JsonElement json = JsonParser.parseReader(reader);
                TagFile file = TagFile.CODEC.parse(JsonOps.INSTANCE, json).getOrThrow(false, error -> {});
                if (file.replace()) {
                    tagEntries.clear();
                }
                tagEntries.addAll(file.entries());
            } catch (Exception e) {
                ValkyrienSails.LOGGER.warn("Failed reading dimension tag '{}' from data pack '{}'", tagId, resource.sourcePackId(), e);
            }
        }
    }

    private void collect(ResourceLocation tagId, Set<ResourceLocation> dimensions, Set<ResourceLocation> visitedTags) {
        if (!visitedTags.add(tagId)) {
            return;
        }
        for (TagEntry entry : entries.getOrDefault(tagId, List.of())) {
            if (entry.isTag()) {
                collect(entry.getId(), dimensions, visitedTags);
            } else {
                dimensions.add(entry.getId());
            }
        }
    }
}
