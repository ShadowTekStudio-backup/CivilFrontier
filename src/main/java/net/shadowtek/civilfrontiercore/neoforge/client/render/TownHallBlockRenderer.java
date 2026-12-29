package net.shadowtek.civilfrontiercore.neoforge.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.block.entity.TownHallBlockEntity;
import net.shadowtek.civilfrontiercore.neoforge.client.model.TownHallModel;
import software.bernie.geckolib.model.DefaultedBlockGeoModel;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

public class TownHallBlockRenderer extends GeoBlockRenderer<TownHallBlockEntity> {
    public TownHallBlockRenderer(BlockEntityRendererProvider.Context context) {
        super(new TownHallModel(ResourceLocation.fromNamespaceAndPath(CivilFrontierCoreMod.MOD_ID, "town_hall")));
    }


}