package com.safariking;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/** Small multi-block signatures; a missing/unloaded required block never counts as a match. */
public final class CrystalHollowsStructures {
    private record Part(BlockPos offset, Predicate<BlockState> accepts) {}
    private record Signature(CrystalHollowsRules.Target target, Part origin, List<Part> parts) {}

    private static final List<Signature> SIGNATURES = List.of(
        new Signature(CrystalHollowsRules.Target.KEY_GUARDIAN, block(0, 0, 0, Blocks.HOPPER), List.of(
            block(-3, 0, 3, Blocks.HOPPER), slab(-2, -3, 1, SlabType.BOTTOM))),
        new Signature(CrystalHollowsRules.Target.KEY_GUARDIAN, stair(0, 0, 0, Blocks.JUNGLE_STAIRS, Half.BOTTOM), List.of(
            block(-1, -1, 0, Blocks.GRANITE), block(-1, -2, 0, Blocks.POLISHED_GRANITE),
            block(-5, -1, 0, Blocks.GRANITE), block(-5, -2, 0, Blocks.POLISHED_GRANITE),
            block(0, -3, -1, Blocks.STONE_BRICK_STAIRS))),
        new Signature(CrystalHollowsRules.Target.CORLEONE, block(0, 0, 0, Blocks.POLISHED_ANDESITE), List.of(
            block(0, 1, 1, Blocks.STONE_BRICK_STAIRS), block(0, 1, -1, Blocks.STONE_BRICK_STAIRS),
            block(0, 1, 0, Blocks.COBBLESTONE_WALL), slab(0, 3, 0, SlabType.DOUBLE), slab(0, 4, 0, SlabType.BOTTOM))),
        new Signature(CrystalHollowsRules.Target.CORLEONE, block(0, 0, 0, Blocks.FIRE), List.of(
            block(0, -1, 0, Blocks.STONE), stair(0, -2, 0, Blocks.STONE_BRICK_STAIRS, Half.TOP),
            stair(-1, -1, 0, Blocks.STONE_BRICK_STAIRS, Half.TOP), stair(0, -1, -1, Blocks.STONE_BRICK_STAIRS, Half.TOP),
            stair(1, -1, 0, Blocks.STONE_BRICK_STAIRS, Half.TOP), stair(0, -1, 1, Blocks.STONE_BRICK_STAIRS, Half.TOP),
            block(-2, -3, 0, Blocks.DYED_TERRACOTTA.cyan()))),
        new Signature(CrystalHollowsRules.Target.JUNGLE_VILLAGE, block(0, 0, 0, Blocks.JUNGLE_LOG), List.of(
            block(0, 1, 0, Blocks.SPRUCE_STAIRS), block(0, 2, 0, Blocks.SPRUCE_STAIRS),
            block(0, 3, 0, Blocks.JUNGLE_LOG), block(0, 4, 0, Blocks.SPRUCE_STAIRS),
            block(0, 5, 0, Blocks.SPRUCE_STAIRS), block(0, 6, 0, Blocks.JUNGLE_LOG),
            block(0, 7, 0, Blocks.JUNGLE_LOG), block(0, 8, 0, Blocks.JUNGLE_LOG),
            block(0, 9, 0, Blocks.HAY_BLOCK), block(0, 10, 0, Blocks.DYED_TERRACOTTA.yellow())))
    );

    private CrystalHollowsStructures() {}

    private static Part block(int x, int y, int z, Block block) {
        return new Part(new BlockPos(x, y, z), state -> state.is(block));
    }

    private static Part slab(int x, int y, int z, SlabType type) {
        return new Part(new BlockPos(x, y, z), state -> state.is(Blocks.STONE_BRICK_SLAB) && state.getValue(SlabBlock.TYPE) == type);
    }

    private static Part stair(int x, int y, int z, Block block, Half half) {
        return new Part(new BlockPos(x, y, z), state -> state.is(block) && state.getValue(StairBlock.HALF) == half);
    }

    public static boolean isAnchor(BlockState state, boolean guardians, boolean corleone, boolean village) {
        return (guardians && (state.is(Blocks.HOPPER) || state.is(Blocks.JUNGLE_STAIRS)))
            || (corleone && (state.is(Blocks.POLISHED_ANDESITE) || state.is(Blocks.FIRE)))
            || (village && state.is(Blocks.JUNGLE_LOG));
    }

    public static Match find(BlockPos origin, BlockState state, Function<BlockPos, BlockState> loadedState) {
        for (Signature signature : SIGNATURES) {
            if (!signature.origin().accepts().test(state)) continue;
            for (Rotation rotation : Rotation.values()) {
                if (!matches(signature, origin, rotation, loadedState)) continue;
                List<BlockPos> blocks = new ArrayList<>();
                blocks.add(origin.immutable());
                for (Part part : signature.parts()) blocks.add(origin.offset(part.offset().rotate(rotation)));
                return new Match(signature, origin.immutable(), rotation, List.copyOf(blocks));
            }
        }
        return null;
    }

    private static boolean matches(Signature signature, BlockPos origin, Rotation rotation, Function<BlockPos, BlockState> loadedState) {
        BlockState anchor = loadedState.apply(origin);
        if (anchor == null || !signature.origin().accepts().test(anchor)) return false;
        for (Part part : signature.parts()) {
            BlockState state = loadedState.apply(origin.offset(part.offset().rotate(rotation)));
            if (state == null || !part.accepts().test(state)) return false;
        }
        return true;
    }

    public static final class Match {
        private final Signature signature;
        private final BlockPos origin;
        private final Rotation rotation;
        private final List<BlockPos> blocks;

        private Match(Signature signature, BlockPos origin, Rotation rotation, List<BlockPos> blocks) {
            this.signature = signature;
            this.origin = origin;
            this.rotation = rotation;
            this.blocks = blocks;
        }

        public CrystalHollowsRules.Target target() { return signature.target(); }
        public List<BlockPos> blocks() { return blocks; }
        public boolean stillMatches(Function<BlockPos, BlockState> loadedState) {
            return matches(signature, origin, rotation, loadedState);
        }
    }
}
