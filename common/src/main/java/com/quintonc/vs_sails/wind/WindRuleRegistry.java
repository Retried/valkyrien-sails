package com.quintonc.vs_sails.wind;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class WindRuleRegistry {
    private static final WindManager.WindRuleWind NO_WIND = new WindManager.WindRuleWind(
            0.0d,
            new WindManager.WindDirectionSpec(WindManager.WindType.NO_WIND),
            0.0d,
            300,
            new WindManager.WindRuleEffects(0.0d, 0.0d, 0.0d, 0.0d, 0.0d)
    );

    private static volatile List<ResolvedRule> RULES = List.of();

    private WindRuleRegistry() {
    }

    /**
     * @param dimensionTags the dimensions in each tag. Minecraft 1.19.2 does not load tags for dimensions itself.
     */
    public static void replaceAll(
            Map<ResourceLocation, WindManager.WindRuleData> parsedRules,
            Map<ResourceLocation, Collection<ResourceLocation>> dimensionTags
    ) {
        List<ResolvedRule> resolvedRules = parsedRules.entrySet().stream()
                .map(entry -> new ResolvedRule(
                        entry.getKey(),
                        entry.getValue(),
                        resolveTargets(entry.getValue().targets(), dimensionTags)
                ))
                .sorted(Comparator
                        .comparingInt((ResolvedRule rule) -> rule.data().priority()).reversed()
                        .thenComparing(rule -> rule.id().toString()))
                .toList();

        RULES = resolvedRules;
    }

    public static Optional<WindManager.WindRuleData> getRule(ServerLevel level) {
        ResourceLocation dimensionId = level.dimension().location();

        for (ResolvedRule rule : RULES) {
            if (rule.dimensions().contains(dimensionId)) {
                return Optional.of(rule.data());
            }
        }

        return Optional.empty();
    }

    public static WindManager.WindRuleWind getWind(ServerLevel level) {
        return getRule(level)
                .map(WindManager.WindRuleData::wind)
                .orElse(NO_WIND);
    }

    private static Set<ResourceLocation> resolveTargets(
            WindManager.WindRuleTargets targets,
            Map<ResourceLocation, Collection<ResourceLocation>> dimensionTags
    ) {
        Set<ResourceLocation> dimensions = new HashSet<>(parseTargets(targets.dimensions()));
        for (ResourceLocation tagId : parseTargets(targets.dimensionTags())) {
            dimensions.addAll(dimensionTags.getOrDefault(tagId, List.of()));
        }
        return Set.copyOf(dimensions);
    }

    private static Set<ResourceLocation> parseTargets(List<String> targets) {
        return targets.stream()
                .map(ResourceLocation::tryParse)
                .filter(Objects::nonNull)
                .collect(Collectors.toUnmodifiableSet());
    }

    private record ResolvedRule(
            ResourceLocation id,
            WindManager.WindRuleData data,
            Set<ResourceLocation> dimensions
    ) {
    }
}
