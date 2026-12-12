package com.abdou.customgear;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The F12 menu. */
public class GearScreen extends Screen {
    private static final Component OWNER = Component.literal("عبدو سكورب اند ديفنوف");
    private static final Component SUBTITLE = Component.literal("العُدّة العثمانية");
    private static final int GOLD = 0xFFF8CE4E, PANEL = 0xE0180C10, CREAM = 0xFFF3E6C4;
    private static final int PANEL_W = 320, PANEL_H = 210;

    private final KeyMapping menuKey;

    public GearScreen(KeyMapping menuKey) {
        super(OWNER);
        this.menuKey = menuKey;
    }

    private int left() { return width / 2 - PANEL_W / 2; }
    private int top() { return Math.max(2, height / 2 - PANEL_H / 2); }
    private int slotX(int i) { return left() + 10 + (i % 2) * 154; }
    private int slotY(int i) { return top() + 72 + (i / 2) * 23; }

    @Override
    protected void init() {
        addRenderableWidget(CycleButton.onOffBuilder(GearConfig.enabled())
                .create(width / 2 - 100, top() + 45, 200, 20, Component.literal("الطابع العثماني"),
                        (button, value) -> GearConfig.setEnabled(value)));

        for (GearType type : GearType.values()) {
            int i = type.ordinal();
            addRenderableWidget(CycleButton.onOffBuilder(GearConfig.isOn(type))
                    .create(slotX(i) + 22, slotY(i), 124, 20, Component.literal(type.label),
                            (button, value) -> GearConfig.set(type, value)));
        }

        int bottom = top() + 172;
        addRenderableWidget(Button.builder(Component.literal("تشغيل الكل"), b -> setAll(true))
                .bounds(left() + 10, bottom, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("إيقاف الكل"), b -> setAll(false))
                .bounds(left() + 112, bottom, 96, 20).build());
        addRenderableWidget(Button.builder(Component.literal("تم"), b -> onClose())
                .bounds(left() + 214, bottom, 96, 20).build());
    }

    private void setAll(boolean on) {
        GearConfig.setEnabled(on);
        for (GearType type : GearType.values()) GearConfig.set(type, on);
        rebuildWidgets();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        int x = left(), y = top();
        graphics.fill(x, y, x + PANEL_W, y + PANEL_H, PANEL);
        graphics.outline(x, y, PANEL_W, PANEL_H, GOLD);
        graphics.outline(x + 3, y + 3, PANEL_W - 6, PANEL_H - 6, 0xFF8C1C24);

        super.extractRenderState(graphics, mouseX, mouseY, delta);

        // The owner's name, large, above everything else.
        graphics.pose().pushMatrix();
        graphics.pose().translate(width / 2f, y + 10f);
        graphics.pose().scale(1.6f, 1.6f);
        graphics.centeredText(font, OWNER, 0, 0, GOLD);
        graphics.pose().popMatrix();
        graphics.centeredText(font, SUBTITLE, width / 2, y + 30, CREAM);

        // Live previews: they go through the same model swap as the items in your hand.
        for (GearType type : GearType.values()) {
            int i = type.ordinal();
            graphics.fakeItem(new ItemStack(type.icon), slotX(i) + 2, slotY(i) + 2);
        }
        graphics.centeredText(font, Component.literal("يظهر لك أنت فقط - F12 للإغلاق"), width / 2, y + 196, 0xFFB8A88A);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void removed() {
        GearConfig.save();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
