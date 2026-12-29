package net.shadowtek.civilfrontiercore.neoforge.client.model;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.shadowtek.civilfrontiercore.neoforge.block.entity.TownHallBlockEntity;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;

public class TownHallModel extends DefaultedBlockGeoModel<TownHallBlockEntity> {

    public TownHallModel(ResourceLocation assetSubpath) {
        super(assetSubpath);
    }

    @Override
    public RenderType getRenderType(TownHallBlockEntity animatable, ResourceLocation texture) {
        return RenderType.entityTranslucent(getTextureResource(animatable));
    }

}
