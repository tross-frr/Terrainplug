package dev.terrain;

import org.bukkit.block.Biome;
import org.bukkit.util.noise.SimplexOctaveGenerator;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

public final class Sampler {
    public static final int SEA = 63;
    private static final Map<Long, Sampler> CACHE = new ConcurrentHashMap<>();

    public static Sampler of(long seed) {
        return CACHE.computeIfAbsent(seed, Sampler::new);
    }

    public static final class Col {
        public int h;
        public double t, hm, c, river;
    }

    private final SimplexOctaveGenerator cont, ridge, temp, humid, warpX, warpZ, detail, river, dither;

    private Sampler(long seed) {
        cont = gen(seed, 1, 4, 1 / 1400.0);
        ridge = gen(seed, 2, 4, 1 / 500.0);
        temp = gen(seed, 3, 3, 1 / 1100.0);
        humid = gen(seed, 4, 3, 1 / 1000.0);
        warpX = gen(seed, 5, 2, 1 / 300.0);
        warpZ = gen(seed, 6, 2, 1 / 300.0);
        detail = gen(seed, 7, 4, 1 / 90.0);
        river = gen(seed, 8, 3, 1 / 700.0);
        dither = gen(seed, 9, 2, 1 / 40.0);
    }

    private static SimplexOctaveGenerator gen(long seed, int salt, int octaves, double scale) {
        SimplexOctaveGenerator g = new SimplexOctaveGenerator(new Random(seed * 31L + salt), octaves);
        g.setScale(scale);
        return g;
    }

    private static double n(SimplexOctaveGenerator g, double x, double z) {
        return g.noise(x, z, 2.0, 0.5, true);
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static double smooth(double e0, double e1, double x) {
        double t = clamp((x - e0) / (e1 - e0), 0, 1);
        return t * t * (3 - 2 * t);
    }

    public Col sample(int x, int z) {
        Col o = new Col();
        double px = x + n(warpX, x, z) * 60;
        double pz = z + n(warpZ, x, z) * 60;

        double c = n(cont, px, pz);
        double t = clamp(n(temp, x, z) * 1.6 + n(dither, x, z) * 0.07, -1, 1);
        double hm = clamp(n(humid, x, z) * 1.6 + n(dither, z, x) * 0.07, -1, 1);

        double base = 64 + c * 30;
        double mask = smooth(0.2, 0.65, c);
        double r = 1 - Math.abs(n(ridge, px, pz));
        double mount = mask * r * r * 85;

        double hotDry = smooth(0.5, 0.9, t) * smooth(0.1, -0.4, hm);
        double rough = (4 + 8 * ((hm + 1) / 2)) * (1 - 0.5 * hotDry);
        double h = base + mount + n(detail, px, pz) * rough;

        double rv = Math.abs(n(river, px, pz));
        double rf = smooth(0.05, 0.0, rv) * smooth(-0.1, 0.1, c) * (1 - smooth(0.5, 0.8, c));
        h = h + (60 - h) * rf;

        o.h = (int) h;
        o.t = t;
        o.hm = hm;
        o.c = c;
        o.river = rf;
        return o;
    }

    public Biome biome(Col s) {
        boolean cold = s.t < -0.25;
        boolean warm = s.t > 0.4;

        if (s.river > 0.45) return cold ? Biome.FROZEN_RIVER : Biome.RIVER;

        if (s.h <= SEA - 2) {
            if (s.h < 40) return Biome.DEEP_OCEAN;
            if (cold) return Biome.COLD_OCEAN;
            if (warm) return Biome.WARM_OCEAN;
            return Biome.OCEAN;
        }
        if (s.h <= SEA + 2 && s.c < 0.2) return cold ? Biome.SNOWY_BEACH : Biome.BEACH;

        if (s.h > 135) return s.t < 0.1 ? Biome.FROZEN_PEAKS : Biome.STONY_PEAKS;
        if (s.h > 105) return cold ? Biome.SNOWY_SLOPES : Biome.WINDSWEPT_HILLS;

        double t = s.t, hm = s.hm;
        if (t < -0.35) return hm < 0 ? Biome.SNOWY_PLAINS : Biome.SNOWY_TAIGA;
        if (t < -0.1) return hm < -0.2 ? Biome.PLAINS : Biome.TAIGA;
        if (t < 0.3) {
            if (hm < -0.1) return Biome.PLAINS;
            if (hm < 0.35) return Biome.FOREST;
            if (hm < 0.6) return Biome.BIRCH_FOREST;
            return s.h <= SEA + 3 ? Biome.SWAMP : Biome.DARK_FOREST;
        }
        if (t < 0.55) return hm < 0.2 ? Biome.SAVANNA : Biome.FOREST;
        if (hm < -0.1) return Biome.DESERT;
        if (hm < 0.15) return Biome.SAVANNA;
        if (hm < 0.5) return Biome.SPARSE_JUNGLE;
        return Biome.JUNGLE;
    }

    public Biome biomeAt(int x, int z) {
        return biome(sample(x, z));
    }
}
