package net.shadowtek.civilfrontiercore.neoforge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadBlock;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadPlacementPlan;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;
import net.shadowtek.civilfrontiercore.neoforge.item.RoadBlockItem;

import java.util.Locale;

@EventBusSubscriber(modid = CivilFrontierCoreMod.MOD_ID, value = Dist.CLIENT)
public final class RoadPreviewRenderer {
    private static RoadPlacementPlan plan;
    private static Component cost;
    private static Component message;
    private static int color;

    // Recheck once per tick, including when an entity moves into a stationary preview.
    @SubscribeEvent
    public static void update(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        plan = null;
        if (mc.level == null || mc.player == null || mc.player.isSpectator() || mc.screen != null) return;
        ItemStack held = mc.player.getMainHandItem();
        if (!(held.getItem() instanceof RoadBlockItem)) held = mc.player.getOffhandItem();
        if (!(held.getItem() instanceof RoadBlockItem item)) return;
        BlockPos start = held.get(DataComponentsInit.ROAD_POS_1.get());
        if (start == null || !(mc.hitResult instanceof BlockHitResult hit)
                || hit.getType() != HitResult.Type.BLOCK) return;

        boolean creative = mc.player.getAbilities().instabuild;
        plan = RoadPlacementPlan.create(mc.level, (RoadBlock) item.getBlock(), start,
                hit.getBlockPos(), hit.getDirection(), held.getCount(), creative);
        color = switch (plan.status()) {
            case READY -> 0x69EDB3;
            case SHORTAGE -> 0xFFB342;
            case SELECT_END -> 0xD1DFEA;
            default -> 0xFF6262;
        };
        message = Component.translatable("civilfrontiercore.road." + plan.status().name().toLowerCase(Locale.ROOT));
        cost = creative
                ? Component.translatable("civilfrontiercore.road.creative", plan.length(), plan.planned().size())
                : Component.translatable("civilfrontiercore.road.cost", plan.length(), plan.planned().size(), held.getCount());
    }

    @SubscribeEvent
    public static void drawWorld(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || plan == null || plan.length() == 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.screen != null) return;
        // AFTER_LEVEL runs after the world renderer restores its model-view stack.
        PoseStack pose = new PoseStack();
        pose.mulPose(event.getModelViewMatrix());
        Vec3 camera = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        RenderType layer = RenderType.entityTranslucentCull(TextureAtlas.LOCATION_BLOCKS);
        VertexConsumer road = buffers.getBuffer(layer);
        RandomSource random = RandomSource.create(42);
        plan.models().forEach((pos, state) -> {
            pose.pushPose();
            // Lift replacements slightly above existing paint to prevent depth flicker.
            pose.translate(pos.getX() - camera.x, pos.getY() - camera.y + 0.006, pos.getZ() - camera.z);
            var model = mc.getBlockRenderer().getBlockModel(state);
            float alpha = mc.level.getBlockState(pos).is(state.getBlock()) ? 0.88F : 0.55F;
            // The road models use unculled faces so the full overhanging tile is included.
            for (var quad : model.getQuads(state, null, random, ModelData.EMPTY, null)) {
                road.putBulkData(pose.last(), quad, 1, 1, 1, alpha, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
            }
            pose.popPose();
        });
        buffers.endBatch(layer);

        VertexConsumer fill = buffers.getBuffer(RenderType.debugQuads());
        int tint = color | (plan.status() == RoadPlacementPlan.Status.READY ? 0x18000000 : 0x55000000);
        for (BlockPos pos : plan.surface()) {
            float x = (float) (pos.getX() - camera.x);
            float y = (float) (pos.getY() - camera.y + 2.5 / 16 + 0.009);
            float z = (float) (pos.getZ() - camera.z);
            var matrix = pose.last().pose();
            fill.addVertex(matrix, x, y, z).setColor(tint);
            fill.addVertex(matrix, x, y, z + 1).setColor(tint);
            fill.addVertex(matrix, x + 1, y, z + 1).setColor(tint);
            fill.addVertex(matrix, x + 1, y, z).setColor(tint);
        }
        buffers.endBatch(RenderType.debugQuads());
        if (!plan.blocked().isEmpty()) {
            VertexConsumer lines = buffers.getBuffer(RenderType.lines());
            for (BlockPos pos : plan.blocked()) {
                AABB box = new AABB(pos).inflate(0.005).move(-camera.x, -camera.y, -camera.z);
                LevelRenderer.renderLineBox(pose, lines, box, 1, 0.15F, 0.12F, 1);
            }
            buffers.endBatch(RenderType.lines());
        }
    }

    @SubscribeEvent
    public static void drawHud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (plan == null || mc.options.hideGui || mc.screen != null) return;
        GuiGraphics gui = event.getGuiGraphics();
        boolean details = plan.length() > 0;
        Component cancel = Component.translatable("civilfrontiercore.road.cancel",
                mc.options.keyShift.getTranslatedKeyMessage(), mc.options.keyUse.getTranslatedKeyMessage());
        int width = Math.max(mc.font.width(cancel), Math.max(mc.font.width(message), details ? mc.font.width(cost) : 0)) + 18;
        int x = (gui.guiWidth() - width) / 2;
        int y = gui.guiHeight() / 2 + 19;
        int bottom = y + (details ? 42 : 30);
        gui.fill(x, y, x + width, bottom, 0xDF111820);
        gui.fill(x, y, x + 2, bottom, 0xFF000000 | color);
        gui.drawCenteredString(mc.font, message, gui.guiWidth() / 2, y + 5, color);
        if (details) gui.drawCenteredString(mc.font, cost, gui.guiWidth() / 2, y + 17, 0xE4EDF5);
        gui.drawCenteredString(mc.font, cancel, gui.guiWidth() / 2, bottom - 13, 0xB8C7D4);
    }
}
