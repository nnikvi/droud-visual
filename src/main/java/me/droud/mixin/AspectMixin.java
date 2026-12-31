package me.droud.mixin;

import me.droud.Droud;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class AspectMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"))
    private void aspect(CallbackInfoReturnable<Matrix4f> cir) {
        if (Droud.aspect == 0) return;
        var w = MinecraftClient.getInstance().getWindow();
        float real = (float) w.getFramebufferWidth() / w.getFramebufferHeight();
        cir.getReturnValue().scaleLocal(real / Droud.ASPECT[Droud.aspect], 1f, 1f);
    }
}
