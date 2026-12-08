package vortx.red.skingrabber.screen;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.entity.player.PlayerModelType;

record SkinModels(Model.Simple wide, Model.Simple slim) {

    static SkinModels bake(EntityModelSet models) {
        return new SkinModels(
                new Model.Simple(models.bakeLayer(ModelLayers.PLAYER), RenderTypes::entityTranslucent),
                new Model.Simple(models.bakeLayer(ModelLayers.PLAYER_SLIM), RenderTypes::entityTranslucent)
        );
    }

    Model.Simple get(PlayerModelType type) {
        return switch (type) {
            case WIDE -> wide;
            case SLIM -> slim;
        };
    }

}
