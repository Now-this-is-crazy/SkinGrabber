package vortx.red.skingrabber.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vortx.red.skingrabber.target.NameTagTracker;

@Mixin(EntityRenderer.class)
abstract class EntityRendererMixin {

    @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
    private void skingrabber$trackNameTag(Entity entity, float partialTicks, CallbackInfoReturnable<EntityRenderState> cir) {
        if (entity instanceof Avatar avatar) {
            NameTagTracker.record(avatar, cir.getReturnValue());
        }
    }

}
