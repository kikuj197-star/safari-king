package com.safariking;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Budgeted scans of loaded sections only. Nothing is saved to disk or retained across servers. */
public final class CrystalHollowsExplorer {
    public static final int LAVA_COLOR = 0xFF8C24;
    private static final int MAX_SECTIONS_PER_TICK = 4;
    private static final int SCAN_RADIUS_CHUNKS = 12;
    private static final int MAX_JASPER_BOXES = 2048;
    private static final int MAX_LAVA_BOXES = 1024;
    private static final Map<SectionKey, Samples> samples = new HashMap<>();
    private static final ArrayDeque<Work> pending = new ArrayDeque<>();
    private static ClientLevel level;
    private static int ticks;
    private static int nextScan;
    private static boolean lastGrotto;
    private static boolean lastLava;
    private static boolean lastGuardians;
    private static boolean lastCorleone;
    private static boolean lastVillage;
    private static volatile List<HighlightTargetTracker.HighlightBox> jasperBoxes = List.of();
    private static volatile List<HighlightTargetTracker.HighlightBox> lavaBoxes = List.of();
    private static volatile List<HighlightTargetTracker.HighlightBox> structureBoxes = List.of();

    private record SectionKey(int x, int y, int z) {}
    private record Work(SectionKey key, LevelChunk chunk, LevelChunkSection section) {}
    private record Samples(LevelChunk chunk, Set<BlockPos> jasper, Set<BlockPos> lava, List<CrystalHollowsStructures.Match> structures) {}

    private CrystalHollowsExplorer() {}

    public static void tick(Minecraft client) {
        KingConfig config = SafariKingMod.CONFIG;
        if (!config.enabled || !KingLocationTracker.isCrystalHollows() || client.level == null || client.player == null
                || (!config.crystalHollowsFairyGrotto && !config.crystalHollowsHighLava
                    && !config.crystalHollowsKeyGuardian && !config.crystalHollowsCorleone && !config.crystalHollowsJungleVillage)) {
            reset();
            return;
        }
        if (level != client.level || lastGrotto != config.crystalHollowsFairyGrotto || lastLava != config.crystalHollowsHighLava
                || lastGuardians != config.crystalHollowsKeyGuardian || lastCorleone != config.crystalHollowsCorleone
                || lastVillage != config.crystalHollowsJungleVillage) {
            reset();
            level = client.level;
            lastGrotto = config.crystalHollowsFairyGrotto;
            lastLava = config.crystalHollowsHighLava;
            lastGuardians = config.crystalHollowsKeyGuardian;
            lastCorleone = config.crystalHollowsCorleone;
            lastVillage = config.crystalHollowsJungleVillage;
        }
        ticks++;
        if (pending.isEmpty() && ticks >= nextScan) {
            enqueueLoadedSections(client);
            nextScan = ticks + 40;
        }
        for (int count = 0; count < MAX_SECTIONS_PER_TICK && !pending.isEmpty(); count++) {
            Work work = pending.removeFirst();
            if (loadedChunk(work.key().x(), work.key().z()) != work.chunk()) continue;
            if (work.chunk().getSection(work.chunk().getSectionIndex(work.key().y() << 4)) != work.section()) continue;
            samples.put(work.key(), scan(work));
        }
        if (ticks % 10 == 0) rebuildBoxes(client);
    }

    private static void enqueueLoadedSections(Minecraft client) {
        int centerX = client.player.blockPosition().getX() >> 4;
        int centerZ = client.player.blockPosition().getZ() >> 4;
        int radius = Math.min(SCAN_RADIUS_CHUNKS, client.options.getEffectiveRenderDistance());
        List<Work> work = new ArrayList<>();
        Set<SectionKey> relevant = new HashSet<>();
        for (int x = centerX - radius; x <= centerX + radius; x++) {
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                LevelChunk chunk = loadedChunk(x, z);
                if (chunk == null) continue;
                LevelChunkSection[] sections = chunk.getSections();
                for (int index = 0; index < sections.length; index++) {
                    int sectionY = chunk.getSectionYFromSectionIndex(index);
                    if (sectionY < 0) continue;
                    LevelChunkSection section = sections[index];
                    boolean scanLava = lastLava && (sectionY << 4) + 15 >= CrystalHollowsRules.MINIMUM_LAVA_Y;
                    if (section.hasOnlyAir() || !section.maybeHas(state ->
                            (lastGrotto && CrystalHollowsRules.isJasper(state)) || (scanLava && state.is(Blocks.LAVA))
                            || CrystalHollowsStructures.isAnchor(state, lastGuardians, lastCorleone, lastVillage))) continue;
                    SectionKey key = new SectionKey(x, sectionY, z);
                    relevant.add(key);
                    work.add(new Work(key, chunk, section));
                }
            }
        }
        samples.keySet().retainAll(relevant);
        work.sort(Comparator.comparingDouble(item -> {
            double dx = (item.key().x() << 4) + 8 - client.player.getX();
            double dz = (item.key().z() << 4) + 8 - client.player.getZ();
            return dx * dx + dz * dz;
        }));
        pending.addAll(work);
    }

    private static Samples scan(Work work) {
        Set<BlockPos> jasper = new HashSet<>();
        Set<BlockPos> lava = new HashSet<>();
        List<CrystalHollowsStructures.Match> structures = new ArrayList<>();
        int baseX = work.key().x() << 4;
        int baseY = work.key().y() << 4;
        int baseZ = work.key().z() << 4;
        BlockPos.MutableBlockPos above = new BlockPos.MutableBlockPos();
        for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
                for (int x = 0; x < 16; x++) {
                    BlockState state = work.section().getBlockState(x, y, z);
                    if (CrystalHollowsStructures.isAnchor(state, lastGuardians, lastCorleone, lastVillage)) {
                        BlockPos pos = new BlockPos(baseX + x, baseY + y, baseZ + z);
                        CrystalHollowsStructures.Match match = CrystalHollowsStructures.find(pos, state, CrystalHollowsExplorer::loadedState);
                        if (match != null && enabled(match.target())) structures.add(match);
                    }
                    if (lastGrotto && CrystalHollowsRules.isJasper(state)) {
                        jasper.add(new BlockPos(baseX + x, baseY + y, baseZ + z));
                    }
                    if (lastLava && CrystalHollowsRules.isHighLava(state, baseY + y)) {
                        above.set(baseX + x, baseY + y + 1, baseZ + z);
                        if (!level.getBlockState(above).is(Blocks.LAVA)) {
                            lava.add(new BlockPos(baseX + x, baseY + y, baseZ + z));
                        }
                    }
                }
            }
        }
        return new Samples(work.chunk(), jasper, lava, structures);
    }

    private static void rebuildBoxes(Minecraft client) {
        samples.entrySet().removeIf(entry -> loadedChunk(entry.getKey().x(), entry.getKey().z()) != entry.getValue().chunk());
        List<HighlightTargetTracker.HighlightBox> jasper = new ArrayList<>();
        Set<BlockPos> surfaces = new HashSet<>();
        Map<BlockPos, Integer> structurePoints = new HashMap<>();
        for (Samples sample : samples.values()) {
            sample.structures().removeIf(match -> !match.stillMatches(CrystalHollowsExplorer::loadedState));
            for (CrystalHollowsStructures.Match match : sample.structures()) {
                if (enabled(match.target())) for (BlockPos pos : match.blocks()) structurePoints.put(pos, match.target().color());
            }
            sample.jasper().removeIf(pos -> !CrystalHollowsRules.isJasper(level.getBlockState(pos)));
            sample.lava().removeIf(pos -> !CrystalHollowsRules.isHighLava(level.getBlockState(pos), pos.getY())
                || level.getBlockState(pos.above()).is(Blocks.LAVA));
            for (BlockPos pos : sample.jasper()) {
                jasper.add(new HighlightTargetTracker.HighlightBox(new AABB(pos).inflate(0.01),
                    CrystalHollowsRules.Target.FAIRY_GROTTO.color()));
            }
            surfaces.addAll(sample.lava());
        }
        Vec3 player = client.player.position();
        structureBoxes = structurePoints.entrySet().stream()
            .sorted(Comparator.comparingDouble(entry -> Vec3.atCenterOf(entry.getKey()).distanceToSqr(player)))
            .limit(2048).map(entry -> new HighlightTargetTracker.HighlightBox(new AABB(entry.getKey()).inflate(0.015), entry.getValue())).toList();
        jasper.sort(Comparator.comparingDouble(box -> box.bounds().getCenter().distanceToSqr(player)));
        jasperBoxes = List.copyOf(jasper.subList(0, Math.min(jasper.size(), MAX_JASPER_BOXES)));
        List<AABB> lava = new ArrayList<>(CrystalHollowsRules.lavaSurfaceBoxes(surfaces));
        lava.sort(Comparator.comparingDouble(box -> box.getCenter().distanceToSqr(player)));
        lavaBoxes = lava.stream().limit(MAX_LAVA_BOXES)
            .map(box -> new HighlightTargetTracker.HighlightBox(box, LAVA_COLOR)).toList();
    }

    private static LevelChunk loadedChunk(int x, int z) {
        return level == null ? null : level.getChunkSource().getChunk(x, z, ChunkStatus.FULL, false);
    }

    private static BlockState loadedState(BlockPos pos) {
        LevelChunk chunk = loadedChunk(pos.getX() >> 4, pos.getZ() >> 4);
        return chunk == null ? null : chunk.getBlockState(pos);
    }

    private static boolean enabled(CrystalHollowsRules.Target target) {
        return switch (target) {
            case KEY_GUARDIAN -> lastGuardians;
            case CORLEONE -> lastCorleone;
            case JUNGLE_VILLAGE -> lastVillage;
            case FAIRY_GROTTO -> lastGrotto;
        };
    }

    public static List<HighlightTargetTracker.HighlightBox> jasperBoxes() { return jasperBoxes; }
    public static List<HighlightTargetTracker.HighlightBox> lavaBoxes() { return lavaBoxes; }
    public static List<HighlightTargetTracker.HighlightBox> structureBoxes() { return structureBoxes; }

    public static void reset() {
        level = null;
        ticks = 0;
        nextScan = 0;
        pending.clear();
        samples.clear();
        jasperBoxes = List.of();
        lavaBoxes = List.of();
        structureBoxes = List.of();
    }
}
