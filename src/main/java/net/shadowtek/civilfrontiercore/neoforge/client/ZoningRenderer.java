package net.shadowtek.civilfrontiercore.neoforge.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;
import net.shadowtek.civilfrontiercore.neoforge.block.TownHallBlock;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;
import net.shadowtek.civilfrontiercore.neoforge.item.ZoningToolItem;
import net.shadowtek.civilfrontiercore.neoforge.network.s2c.ZoningData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@EventBusSubscriber(modid = CivilFrontierCoreMod.MOD_ID, value = Dist.CLIENT)
public final class ZoningRenderer {
    private static final int INVALID = 0xFF5050;
    private static final List<Plot> incoming = new ArrayList<>();
    private static List<Plot> plots = List.of();
    private static ZoningData city;
    private static ZoneType active;
    private static BlockPos preview;
    private static boolean visible, invalid;
    private static Component title, hint;

    public static void receive(ZoningData data) {
        if (data.first()) incoming.clear();
        incoming.addAll(data.plots());
        if (data.last()) {
            city = data;
            plots = List.copyOf(incoming);
            incoming.clear();
        }
    }

    @SubscribeEvent
    public static void disconnect(ClientPlayerNetworkEvent.LoggingOut event) {
        incoming.clear();
        plots = List.of();
        city = null;
        active = null;
        visible = false;
    }

    private static Component text(String key) {
        return Component.translatable("civilfrontiercore.zoning." + key);
    }

    private static int color(ZoneType type) {
        return switch (type) {
            case RESIDENTIAL -> 0x55E684;
            case COMMERCIAL -> 0x52ABFF;
            case INDUSTRIAL -> 0xFFCF46;
        };
    }

    @SubscribeEvent
    public static void update(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        visible = invalid = false;
        active = null;
        preview = null;
        if (mc.player == null || mc.level == null || mc.player.isSpectator()) return;
        ItemStack held = ZoningToolItem.heldBy(mc.player);
        if (held.isEmpty()) return;
        active = ZoningToolItem.zone(held);
        UUID id = held.get(DataComponentsInit.CITY_ID.get());
        hint = text("bind");
        if (id == null) {
            title = text("unbound");
            return;
        }
        if (city == null || !id.equals(city.cityId())) {
            title = text("loading");
            hint = Component.empty();
            return;
        }
        if (!city.exists()) {
            title = text("missing");
            hint = Component.empty();
            invalid = true;
            return;
        }

        visible = true;
        title = Component.literal(city.name());
        hint = text("cycle");
        if (!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return;
        BlockPos pos = hit.getBlockPos();
        if (mc.level.getBlockState(pos).getBlock() instanceof TownHallBlock) {
            hint = text("hall");
            return;
        }
        if (mc.player.isShiftKeyDown()) return;
        preview = pos;
        var result = ZoningToolItem.check(mc.level, pos, active, plots);
        invalid = result != ZoningToolItem.Placement.READY;
        hint = switch (result) {
            case READY -> text("ready");
            case ROAD -> text("road");
            case OVERLAP -> text("overlap");
        };
    }

    @SubscribeEvent
    public static void world(RenderLevelStageEvent event) {
        if (!visible || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null || mc.level == null) return;
        Vec3 eye = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        var fill = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f matrix = event.getModelViewMatrix();
        for (Plot plot : plots) {
            BlockPos pos = plot.getCenter();
            if (!mc.level.hasChunkAt(pos) || !event.getFrustum().isVisible(new AABB(pos).inflate(Plot.RADIUS))) continue;
            drawPlot(fill, matrix, eye, pos, color(plot.type()), false);
        }
        if (preview != null) drawPlot(fill, matrix, eye, preview, invalid ? INVALID : color(active), true);
        buffers.endBatch(RenderType.debugQuads());
    }

    private static void drawPlot(VertexConsumer out, Matrix4f matrix, Vec3 eye, BlockPos pos, int rgb, boolean ghost) {
        float x = (float) (pos.getX() - Plot.RADIUS - eye.x);
        float z = (float) (pos.getZ() - Plot.RADIUS - eye.z);
        float y = (float) (pos.getY() + 1 - eye.y + (ghost ? 0.035 : 0.015));
        float right = x + Plot.SIZE, bottom = z + Plot.SIZE;
        float w = ghost ? 0.105F : 0.055F;
        int edge = rgb | (ghost ? 0xF0000000 : 0xBA000000);
        quad(out, matrix, x + w, z + w, right - w, bottom - w, y, rgb | (ghost ? 0x66000000 : 0x35000000));
        quad(out, matrix, x, z, right, z + w, y, edge);
        quad(out, matrix, x, bottom - w, right, bottom, y, edge);
        quad(out, matrix, x, z + w, x + w, bottom - w, y, edge);
        quad(out, matrix, right - w, z + w, right, bottom - w, y, edge);
        if (ghost) quad(out, matrix, x + Plot.RADIUS, z + Plot.RADIUS,
                right - Plot.RADIUS, bottom - Plot.RADIUS, y + 0.004F, rgb | 0x99000000);
    }

    private static void quad(VertexConsumer out, Matrix4f matrix, float x, float z, float r, float b, float y, int tint) {
        out.addVertex(matrix, x, y, z).setColor(tint);
        out.addVertex(matrix, x, y, b).setColor(tint);
        out.addVertex(matrix, r, y, b).setColor(tint);
        out.addVertex(matrix, r, y, z).setColor(tint);
    }

    @SubscribeEvent
    public static void hud(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (active == null || mc.screen != null || mc.options.hideGui) return;
        GuiGraphics gui = event.getGuiGraphics();
        Component zone = text(active.getSerializedName());
        int tint = color(active);
        String label = title.getString();
        if (mc.font.width(label) > 190) label = mc.font.plainSubstrByWidth(label, 180) + "...";
        int width = Math.max(mc.font.width(label), Math.max(mc.font.width(zone), mc.font.width(hint)));
        gui.fill(8, 8, 26 + width, 53, 0xDA101B24);
        gui.fill(8, 8, 11, 53, 0xFF000000 | (invalid ? INVALID : tint));
        gui.drawString(mc.font, label, 17, 14, 0xFFFFFF);
        gui.drawString(mc.font, zone, 17, 26, tint);
        gui.drawString(mc.font, hint, 17, 38, invalid ? INVALID : 0xD4DFE8);
    }
}
