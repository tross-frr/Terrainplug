package dev.terrain;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Biome;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public final class TerrainGenerator extends ChunkGenerator {

    @Override
    public void generateNoise(WorldInfo info, Random random, int cx, int cz, ChunkData data) {
        Sampler s = Sampler.of(info.getSeed());
        int min = info.getMinHeight();

        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                Sampler.Col col = s.sample(cx * 16 + x, cz * 16 + z);
                int h = col.h;
                Material[] pal = palette(s.biome(col));

                data.setBlock(x, min, z, Material.BEDROCK);
                if (min + 1 < 0) data.setRegion(x, min + 1, z, x + 1, 0, z + 1, Material.DEEPSLATE);

                int stoneTop = Math.max(0, h - 4);
                if (stoneTop > 0) data.setRegion(x, 0, z, x + 1, stoneTop, z + 1, Material.STONE);
                if (h > stoneTop) data.setRegion(x, stoneTop, z, x + 1, h, z + 1, pal[1]);
                data.setBlock(x, h, z, pal[0]);

                if (h < Sampler.SEA) {
                    data.setRegion(x, h + 1, z, x + 1, Sampler.SEA + 1, z + 1, Material.WATER);
                }
            }
        }
    }

    private static Material[] palette(Biome b) {
        if (b == Biome.DESERT || b == Biome.BEACH || b == Biome.SNOWY_BEACH || b == Biome.WARM_OCEAN
                || b == Biome.OCEAN || b == Biome.RIVER || b == Biome.FROZEN_RIVER)
            return new Material[]{Material.SAND, Material.SANDSTONE};
        if (b == Biome.DEEP_OCEAN || b == Biome.COLD_OCEAN)
            return new Material[]{Material.GRAVEL, Material.GRAVEL};
        if (b == Biome.STONY_PEAKS || b == Biome.WINDSWEPT_HILLS)
            return new Material[]{Material.STONE, Material.STONE};
        if (b == Biome.FROZEN_PEAKS || b == Biome.SNOWY_SLOPES)
            return new Material[]{Material.SNOW_BLOCK, Material.STONE};
        return new Material[]{Material.GRASS_BLOCK, Material.DIRT};
    }

    @Override
    public Location getFixedSpawnLocation(World world, Random random) {
        Sampler s = Sampler.of(world.getSeed());
        for (int r = 0; r < 4000; r += 32) {
            for (int a = 0; a < 8; a++) {
                int x = (int) (Math.cos(a * Math.PI / 4) * r);
                int z = (int) (Math.sin(a * Math.PI / 4) * r);
                int h = s.sample(x, z).h;
                if (h >= Sampler.SEA + 2 && h < 100) return new Location(world, x + 0.5, h + 1, z + 0.5);
            }
        }
        return new Location(world, 0, 100, 0);
    }

    @Override public boolean shouldGenerateCaves() { return true; }
    @Override public boolean shouldGenerateDecorations() { return true; }
    @Override public boolean shouldGenerateMobs() { return true; }
    @Override public boolean shouldGenerateStructures() { return true; }
}
