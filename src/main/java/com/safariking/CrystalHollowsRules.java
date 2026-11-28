package com.safariking;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

/** Identification and geometry rules shared by both supported Minecraft builds. */
public final class CrystalHollowsRules {
    public static final int MINIMUM_LAVA_Y = 64;
    private static final Pattern FORMATTING = Pattern.compile("§[0-9a-fk-orx]", Pattern.CASE_INSENSITIVE);

    public enum Target {
        KEY_GUARDIAN("key guardian", 0xFFD54A),
        CORLEONE("(?:boss )?corleone", 0xFF5555),
        JUNGLE_VILLAGE("odawa|kalhuiki youngling|kalhuiki elder", 0x55FF55),
        FAIRY_GROTTO("butterfly", 0xFF77DD);

        private final Pattern name;
        private final int color;

        Target(String expression, int color) {
            name = Pattern.compile("(?<![a-z0-9_])(?:" + expression + ")(?![a-z0-9_])", Pattern.CASE_INSENSITIVE);
            this.color = color;
        }

        public int color() { return color; }
    }

    private CrystalHollowsRules() {}

    public static Target identify(String label) {
        if (label == null) return null;
        String plain = FORMATTING.matcher(label).replaceAll("").replaceAll("\\s+", " ").strip();
        for (Target target : Target.values()) if (target.name.matcher(plain).find()) return target;
        return null;
    }

    public static boolean isJasper(BlockState state) {
        return state.is(Blocks.STAINED_GLASS.magenta()) || state.is(Blocks.STAINED_GLASS_PANE.magenta());
    }

    public static boolean isHighLava(BlockState state, int y) {
        return y >= MINIMUM_LAVA_Y && state.is(Blocks.LAVA);
    }

    /** Merge only identical adjacent horizontal runs; holes and separate pools remain separate. */
    public static List<AABB> lavaSurfaceBoxes(Set<BlockPos> surfaces) {
        record Row(int y, int z) {}
        record Strip(int y, int startX, int endX) {}
        Map<Row, TreeSet<Integer>> rows = new HashMap<>();
        for (BlockPos pos : surfaces) {
            if (pos.getY() < MINIMUM_LAVA_Y) continue;
            rows.computeIfAbsent(new Row(pos.getY(), pos.getZ()), ignored -> new TreeSet<>()).add(pos.getX());
        }
        Map<Strip, TreeSet<Integer>> strips = new HashMap<>();
        rows.forEach((row, xs) -> {
            Integer start = null;
            int previous = 0;
            for (int x : xs) {
                if (start != null && x != previous + 1) {
                    strips.computeIfAbsent(new Strip(row.y(), start, previous + 1), ignored -> new TreeSet<>()).add(row.z());
                    start = null;
                }
                if (start == null) start = x;
                previous = x;
            }
            if (start != null) {
                strips.computeIfAbsent(new Strip(row.y(), start, previous + 1), ignored -> new TreeSet<>()).add(row.z());
            }
        });
        List<AABB> boxes = new ArrayList<>();
        strips.forEach((strip, zs) -> {
            Integer start = null;
            int previous = 0;
            for (int z : zs) {
                if (start != null && z != previous + 1) {
                    boxes.add(new AABB(strip.startX(), strip.y() + 0.8, start,
                        strip.endX(), strip.y() + 1.01, previous + 1));
                    start = null;
                }
                if (start == null) start = z;
                previous = z;
            }
            if (start != null) {
                boxes.add(new AABB(strip.startX(), strip.y() + 0.8, start,
                    strip.endX(), strip.y() + 1.01, previous + 1));
            }
        });
        return List.copyOf(boxes);
    }
}
