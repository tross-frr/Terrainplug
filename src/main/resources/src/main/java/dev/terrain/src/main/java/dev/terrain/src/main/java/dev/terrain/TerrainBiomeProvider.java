package dev.terrain;

import org.bukkit.block.Biome;
import org.bukkit.generator.BiomeProvider;
import org.bukkit.generator.WorldInfo;

import java.util.List;

public final class TerrainBiomeProvider extends BiomeProvider {
    @Override
    public Biome getBiome(WorldInfo info, int x, int y, int z) {
        return Sampler.of(info.getSeed()).biomeAt(x, z);
    }

    @Override
    public List<Biome> getBiomes(WorldInfo info) {
        return List.of(Biome.PLAINS, Biome.FOREST, Biome.BIRCH_FOREST, Biome.DARK_FOREST,
                Biome.SWAMP, Biome.TAIGA, Biome.SNOWY_PLAINS, Biome.SNOWY_TAIGA,
                Biome.SAVANNA, Biome.DESERT, Biome.SPARSE_JUNGLE, Biome.JUNGLE,
                Biome.BEACH, Biome.SNOWY_BEACH, Biome.RIVER, Biome.FROZEN_RIVER,
                Biome.OCEAN, Biome.DEEP_OCEAN, Biome.COLD_OCEAN, Biome.WARM_OCEAN,
                Biome.WINDSWEPT_HILLS, Biome.SNOWY_SLOPES, Biome.FROZEN_PEAKS, Biome.STONY_PEAKS);
    }
}
