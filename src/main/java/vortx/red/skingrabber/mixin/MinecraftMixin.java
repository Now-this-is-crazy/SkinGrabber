package vortx.red.skingrabber.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vortx.red.skingrabber.target.TargetHighlight;

@Mixin(Minecraft.class)
abstract class MinecraftMixin {

    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void skingrabber$outlineTarget(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (TargetHighlight.isHighlighted(entity)) {
            cir.setReturnValue(true);
        }
    }

}
