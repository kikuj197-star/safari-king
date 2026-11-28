package com.safariking;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

public final class CrystalHollowsConfigScreen extends Screen {
    private final Screen parent;

    public CrystalHollowsConfigScreen(Screen parent) {
        super(Component.literal("Crystal Hollows"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        KingConfig config = SafariKingMod.CONFIG;
        int panelWidth = Math.min(500, width - 30);
        int left = (width - panelWidth) / 2;
        int columnWidth = (panelWidth - 12) / 2;
        StringWidget heading = new StringWidget(title, font);
        heading.setX((width - heading.getWidth()) / 2);
        heading.setY(20);
        addRenderableOnly(heading);
        addRenderableOnly(new MultiLineTextWidget(20, 42,
            Component.literal("Through-wall highlights for loaded Crystal Hollows structures and targets."), font)
            .setMaxWidth(width - 40).setCentered(true));

        feature(0, left, columnWidth, "Structure chests", config.crystalHollowsStructureChests,
            value -> config.crystalHollowsStructureChests = value, "Static reward chests; excludes powder-mining chests.");
        feature(1, left, columnWidth, "Key Guardian", config.crystalHollowsKeyGuardian,
            value -> config.crystalHollowsKeyGuardian = value, "Gold: matching blocks in both guardian structures, before mobs spawn.");
        feature(2, left, columnWidth, "Fairy Grotto", config.crystalHollowsFairyGrotto,
            value -> config.crystalHollowsFairyGrotto = value, "Pink: Jasper blocks and loaded Butterflies.");
        feature(3, left, columnWidth, "Jungle Village", config.crystalHollowsJungleVillage,
            value -> config.crystalHollowsJungleVillage = value, "Green: village building blocks, Odawa and village inhabitants.");
        feature(4, left, columnWidth, "Boss Corleone", config.crystalHollowsCorleone,
            value -> config.crystalHollowsCorleone = value, "Red: matching blocks in both Corleone structures, before mobs spawn.");
        feature(5, left, columnWidth, "Lava at Y >= 64", config.crystalHollowsHighLava,
            value -> config.crystalHollowsHighLava = value, "Orange: lava surfaces at Y=64 and above, visible through walls.");
        addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
            .bounds(left, height - 32, panelWidth, 20).build());
    }

    private void feature(int index, int left, int columnWidth, String name, boolean initial,
                         Consumer<Boolean> setter, String description) {
        CycleButton<Boolean> button = CycleButton.onOffBuilder(initial).create(
            left + (index % 2) * (columnWidth + 12), 86 + (index / 2) * 26,
            columnWidth, 20, Component.literal(name), (cycle, value) -> {
                setter.accept(value);
                SafariKingMod.CONFIG.save();
                HighlightTargetTracker.reset();
                CrystalHollowsChestTracker.reset();
                CrystalHollowsExplorer.reset();
            });
        button.active = SafariKingMod.CONFIG.enabled;
        button.setTooltip(Tooltip.create(Component.literal(description)));
        addRenderableWidget(button);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
