package com.abdou.customgear;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Tool families that can be turned on and off from the menu. */
public enum GearType {
    SWORD("sword", "القليج (السيف)", Items.DIAMOND_SWORD),
    AXE("axe", "الطبر (الفأس)", Items.DIAMOND_AXE),
    PICKAXE("pickaxe", "المعول", Items.DIAMOND_PICKAXE),
    SHOVEL("shovel", "المجرفة", Items.DIAMOND_SHOVEL),
    HOE("hoe", "المنجل الهلالي", Items.DIAMOND_HOE),
    SPEAR("spear", "المزراق (الرمح)", Items.DIAMOND_SPEAR),
    MACE("mace", "الدبوس (الكرز)", Items.MACE),
    BOW("bow", "القوس العثماني", Items.BOW);

    public final String id;
    public final String label;
    public final Item icon;

    GearType(String id, String label, Item icon) {
        this.id = id;
        this.label = label;
        this.icon = icon;
    }

    /** Family of a vanilla item path such as "iron_sword", or null if we have no model for it. */
    public static GearType of(String path) {
        if (path.equals("mace")) return MACE;
        if (path.equals("bow")) return BOW;
        int split = path.indexOf('_');
        if (split < 0) return null;
        switch (path.substring(0, split)) {
            case "wooden", "stone", "copper", "iron", "golden", "diamond", "netherite" -> { }
            default -> { return null; }
        }
        String kind = path.substring(split + 1);
        for (GearType type : values()) {
            if (type != MACE && type != BOW && type.id.equals(kind)) return type;
        }
        return null;
    }
}
