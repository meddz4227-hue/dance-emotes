package com.abdou.customgear.mixin;

import com.abdou.customgear.GearModels;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Picks the model at render time. The item itself is never changed, so servers see nothing. */
@Mixin(ItemModelResolver.class)
public class ItemModelResolverMixin {
    @ModifyExpressionValue(method = "appendItemLayers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;get(Lnet/minecraft/core/component/DataComponentType;)Ljava/lang/Object;"))
    private Object customGear$swapModel(Object original, @Local(argsOnly = true) ItemStack stack) {
        return GearModels.swap(stack, original);
    }
}
