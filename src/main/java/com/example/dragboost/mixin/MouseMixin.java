package com.example.dragboost.mixin;

import com.example.dragboost.DragBoostClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.input.MouseInput;
import org.lwjgl.glfw.GLFW;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"), cancellable = true)
    private void dragboost$onMouseButton(long window, MouseInput input, int action, CallbackInfo ci) {
        // PRESS فقط: الإفلات والاستمرار بالضغط لا يضيفان أي شيء
        if (action == GLFW.GLFW_PRESS && DragBoostClient.onRealPress(input.button())) {
            ci.cancel();
        }
    }
}
