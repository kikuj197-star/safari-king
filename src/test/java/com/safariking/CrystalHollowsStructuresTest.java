package com.safariking;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.HashMap;
import java.util.Map;

public final class CrystalHollowsStructuresTest {
    public static void main(String[] args) {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BlockPos origin = new BlockPos(511, 90, 511);
        Map<BlockPos, BlockState> tower = Map.of(
            BlockPos.ZERO, Blocks.HOPPER.defaultBlockState(),
            new BlockPos(-3, 0, 3), Blocks.HOPPER.defaultBlockState(),
            new BlockPos(-2, -3, 1), Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        for (Rotation rotation : Rotation.values()) {
            Map<BlockPos, BlockState> world = fixture(tower, origin, rotation);
            CrystalHollowsStructures.Match match = CrystalHollowsStructures.find(origin, world.get(origin), world::get);
            expect(match != null && match.target() == CrystalHollowsRules.Target.KEY_GUARDIAN, "tower matches in all rotations across chunk edges");
            expect(match.blocks().size() == 3, "highlight actual signature blocks");
            BlockPos slab = origin.offset(new BlockPos(-2, -3, 1).rotate(rotation));
            world.put(slab, Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP));
            expect(!match.stillMatches(world::get), "wrong slab half invalidates existing highlight");
            world.remove(slab);
            expect(CrystalHollowsStructures.find(origin, world.get(origin), world::get) == null, "unloaded required block does not match");
        }

        Map<BlockPos, BlockState> grave = Map.of(
            BlockPos.ZERO, Blocks.POLISHED_ANDESITE.defaultBlockState(),
            new BlockPos(0, 1, 1), Blocks.STONE_BRICK_STAIRS.defaultBlockState(),
            new BlockPos(0, 1, -1), Blocks.STONE_BRICK_STAIRS.defaultBlockState(),
            new BlockPos(0, 1, 0), Blocks.COBBLESTONE_WALL.defaultBlockState(),
            new BlockPos(0, 3, 0), Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.DOUBLE),
            new BlockPos(0, 4, 0), Blocks.STONE_BRICK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM));
        Map<BlockPos, BlockState> world = fixture(grave, origin, Rotation.CLOCKWISE_90);
        CrystalHollowsStructures.Match corleone = CrystalHollowsStructures.find(origin, world.get(origin), world::get);
        expect(corleone != null && corleone.target() == CrystalHollowsRules.Target.CORLEONE, "Corleone room without any entity");
        world.remove(origin.above());
        expect(!corleone.stillMatches(world::get), "removed structure block removes highlight");
        expect(CrystalHollowsStructures.find(origin, world.get(origin), world::get) == null, "partial room rejected");

        Map<BlockPos, BlockState> bridge = new HashMap<>();
        bridge.put(BlockPos.ZERO, Blocks.FIRE.defaultBlockState());
        bridge.put(new BlockPos(0, -1, 0), Blocks.STONE.defaultBlockState());
        BlockState stairs = Blocks.STONE_BRICK_STAIRS.defaultBlockState().setValue(StairBlock.HALF, Half.TOP);
        for (BlockPos pos : new BlockPos[]{new BlockPos(0, -2, 0), new BlockPos(-1, -1, 0),
                new BlockPos(1, -1, 0), new BlockPos(0, -1, -1), new BlockPos(0, -1, 1)}) bridge.put(pos, stairs);
        bridge.put(new BlockPos(-2, -3, 0), Blocks.DYED_TERRACOTTA.cyan().defaultBlockState());
        world = fixture(bridge, origin, Rotation.COUNTERCLOCKWISE_90);
        expect(CrystalHollowsStructures.find(origin, world.get(origin), world::get).target()
            == CrystalHollowsRules.Target.CORLEONE, "second Corleone structure");

        Map<BlockPos, BlockState> temple = Map.of(
            BlockPos.ZERO, Blocks.JUNGLE_STAIRS.defaultBlockState().setValue(StairBlock.HALF, Half.BOTTOM),
            new BlockPos(-1, -1, 0), Blocks.GRANITE.defaultBlockState(),
            new BlockPos(-1, -2, 0), Blocks.POLISHED_GRANITE.defaultBlockState(),
            new BlockPos(-5, -1, 0), Blocks.GRANITE.defaultBlockState(),
            new BlockPos(-5, -2, 0), Blocks.POLISHED_GRANITE.defaultBlockState(),
            new BlockPos(0, -3, -1), Blocks.STONE_BRICK_STAIRS.defaultBlockState());
        world = fixture(temple, origin, Rotation.CLOCKWISE_180);
        expect(CrystalHollowsStructures.find(origin, world.get(origin), world::get).target()
            == CrystalHollowsRules.Target.KEY_GUARDIAN, "second guardian structure");

        Map<BlockPos, BlockState> village = new HashMap<>();
        BlockState log = Blocks.JUNGLE_LOG.defaultBlockState();
        BlockState spruce = Blocks.SPRUCE_STAIRS.defaultBlockState();
        BlockState[] column = {log, spruce, spruce, log, spruce, spruce, log, log, log,
            Blocks.HAY_BLOCK.defaultBlockState(), Blocks.DYED_TERRACOTTA.yellow().defaultBlockState()};
        for (int y = 0; y < column.length; y++) village.put(origin.above(y), column[y]);
        expect(CrystalHollowsStructures.find(origin, log, village::get).target()
            == CrystalHollowsRules.Target.JUNGLE_VILLAGE, "village without NPCs");
        expect(CrystalHollowsStructures.find(origin, log, ignored -> Blocks.STONE.defaultBlockState()) == null, "ordinary stone not a landmark");
        System.out.println("Structure checks passed: both guardian rooms, both Corleone rooms, village, rotations, unloaded blocks and removal.");
    }

    private static Map<BlockPos, BlockState> fixture(Map<BlockPos, BlockState> relative, BlockPos origin, Rotation rotation) {
        Map<BlockPos, BlockState> result = new HashMap<>();
        relative.forEach((offset, state) -> result.put(origin.offset(offset.rotate(rotation)), state));
        return result;
    }

    private static void expect(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
