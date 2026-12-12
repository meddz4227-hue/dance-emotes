package com.abdou.customgear;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class GearModels {
    /**
     * Returns the Ottoman item model for this stack, or the original one. Only the plain vanilla
     * model is replaced, so items with a custom model from a server keep their own look.
     */
    public static Object swap(ItemStack stack, Object original) {
        if (!GearConfig.enabled() || !(original instanceof Identifier model)) return original;
        if (!model.getNamespace().equals("minecraft")) return original;
        if (!model.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()))) return original;
        GearType type = GearType.of(model.getPath());
        if (type == null || !GearConfig.isOn(type)) return original;
        return Identifier.fromNamespaceAndPath(CustomGearClient.MOD_ID, model.getPath());
    }

    private GearModels() {}
}
