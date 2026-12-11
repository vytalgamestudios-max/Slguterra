package com.vytal.slugterra.slug;
import java.util.List;
public record SlugSpecies(String id, String displayName, String rarity, String element,
 int maxLevel, double baseHealth, double basePower, int captureWeight, String modelId,
 List<String> abilities) {}
