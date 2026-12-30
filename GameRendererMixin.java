package visuals.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import visuals.Visuals;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    // Zoom: hold the key to narrow the field of view
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visuals$zoom(Camera camera, float delta, boolean useSetting, CallbackInfoReturnable<Float> cir) {
        if (useSetting && Visuals.zoom != null && Visuals.zoom.isDown()) {
            cir.setReturnValue(cir.getReturnValue() / 4f);
        }
    }

    // AspectRatio: rescale the horizontal axis of the world projection
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void visuals$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        float target = Visuals.ASPECTS[Visuals.aspect];
        if (target <= 0f) return;
        var window = Minecraft.getInstance().getWindow();
        Matrix4f matrix = new Matrix4f(cir.getReturnValue());
        matrix.m00(matrix.m00() * ((float) window.getWidth() / window.getHeight()) / target);
        cir.setReturnValue(matrix);
    }
}
