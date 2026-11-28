package com.safariking;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class CrystalHollowsRulesTest {
    public static void main(String[] args) {
        expect(CrystalHollowsRules.identify("§e[Lv100] §cKey Guardian §a1M/1M❤")
            == CrystalHollowsRules.Target.KEY_GUARDIAN, "formatted guardian name");
        expect(CrystalHollowsRules.identify("[Lv195] Boss Corleone 1M❤")
            == CrystalHollowsRules.Target.CORLEONE, "boss name");
        expect(CrystalHollowsRules.identify("Odawa CLICK")
            == CrystalHollowsRules.Target.JUNGLE_VILLAGE, "village trader");
        expect(CrystalHollowsRules.identify("[Lv1] Kalhuiki Youngling")
            == CrystalHollowsRules.Target.JUNGLE_VILLAGE, "village inhabitants");
        expect(CrystalHollowsRules.identify("[Lv100] Butterfly")
            == CrystalHollowsRules.Target.FAIRY_GROTTO, "grotto inhabitant");
        for (String name : List.of("Kalhuiki Door Guardian", "Jungle Key", "Corleonite", "MyCorleone_123", "ButterflyFan")) {
            expect(CrystalHollowsRules.identify(name) == null, "do not match unrelated names: " + name);
        }

        Set<BlockPos> rectangle = new HashSet<>();
        for (int x = 15; x < 19; x++) for (int z = 15; z < 18; z++) rectangle.add(new BlockPos(x, 64, z));
        List<AABB> merged = CrystalHollowsRules.lavaSurfaceBoxes(rectangle);
        expect(merged.size() == 1, "merge adjacent blocks across chunk borders");
        expect(area(merged) == 12, "merged surface keeps exact area");
        rectangle.remove(new BlockPos(16, 64, 16));
        rectangle.add(new BlockPos(40, 64, 40));
        rectangle.add(new BlockPos(15, 65, 15));
        rectangle.add(new BlockPos(15, 63, 15));
        List<AABB> separated = CrystalHollowsRules.lavaSurfaceBoxes(rectangle);
        expect(area(separated) == 13, "preserve holes, isolated pools and different heights; exclude Y=63");
        expect(separated.stream().noneMatch(box -> box.contains(16.5, 64.9, 16.5)), "hole is not highlighted");
        expect(CrystalHollowsRules.lavaSurfaceBoxes(Set.of()).isEmpty(), "clearing surfaces clears geometry");

        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        expect(!CrystalHollowsRules.isHighLava(Blocks.LAVA.defaultBlockState(), 63), "below threshold");
        expect(CrystalHollowsRules.isHighLava(Blocks.LAVA.defaultBlockState(), 64), "inclusive threshold");
        expect(CrystalHollowsRules.isHighLava(Blocks.LAVA.defaultBlockState(), 100), "above threshold");
        expect(!CrystalHollowsRules.isHighLava(Blocks.WATER.defaultBlockState(), 100), "water excluded");
        expect(CrystalHollowsRules.isJasper(Blocks.STAINED_GLASS.magenta().defaultBlockState()), "jasper block");
        expect(CrystalHollowsRules.isJasper(Blocks.STAINED_GLASS_PANE.magenta().defaultBlockState()), "jasper pane");
        expect(!CrystalHollowsRules.isJasper(Blocks.STAINED_GLASS.pink().defaultBlockState()), "other glass excluded");
        System.out.println("Crystal Hollows checks passed: names, height threshold, gemstone blocks and pool geometry.");
    }

    private static double area(List<AABB> boxes) {
        return boxes.stream().mapToDouble(box -> (box.maxX - box.minX) * (box.maxZ - box.minZ)).sum();
    }

    private static void expect(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
