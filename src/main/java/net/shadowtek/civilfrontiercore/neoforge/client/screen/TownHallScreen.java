package net.shadowtek.civilfrontiercore.neoforge.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenu;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenuData;
import net.shadowtek.civilfrontiercore.neoforge.network.c2s.TownHallAction;
import net.shadowtek.civilfrontiercore.neoforge.network.c2s.TownHallAction.Action;
import org.lwjgl.glfw.GLFW;

import java.util.Objects;

public class TownHallScreen extends AbstractContainerScreen<TownHallMenu> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            CivilFrontierCoreMod.MOD_ID, "textures/gui/townhall/town_hall.png");
    private static final int PANEL_X = 111;
    private static final int INK = 0x173E40;
    private enum State { LOADING, UNREGISTERED, REGISTERED, RENAMING, CONFIRM_DELETE }

    private State state = State.LOADING;
    private TownHallMenuData displayed;
    private EditBox name;
    private Button create, rename, delete, save, confirm, cancel;
    private boolean waiting;

    public TownHallScreen(TownHallMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 240;
        imageHeight = 160;
    }

    private static Component text(String key, Object... args) {
        return Component.translatable("civilfrontiercore.hall." + key, args);
    }

    @Override
    protected void init() {
        super.init();
        String draft = name == null ? "" : name.getValue();
        name = addRenderableWidget(new EditBox(font, leftPos + 50, topPos + 15, 140, 20, text("name")));
        name.setMaxLength(TownHallAction.MAX_NAME);
        name.setHint(text("name"));
        name.setValue(draft);
        create = button("create", 46, 100, () -> submit(Action.CREATE));
        rename = button("rename", 103, 20, () -> {
            name.setValue(displayed.cityName());
            state = State.RENAMING;
            updateWidgets();
            setFocused(name);
            name.setHighlightPos(0);
        });
        delete = button("delete", 126, 20, () -> {
            state = State.CONFIRM_DELETE;
            updateWidgets();
        });
        save = button("save", 103, 20, () -> submit(Action.RENAME));
        confirm = button("confirm", 103, 20, () -> submit(Action.DELETE));
        cancel = button("cancel", 126, 20, () -> {
            state = State.REGISTERED;
            updateWidgets();
        });
        name.setResponder(value -> updateWidgets());
        refresh();
        updateWidgets();
    }

    private Button button(String key, int y, int height, Runnable click) {
        return addRenderableWidget(Button.builder(text(key), b -> click.run())
                .bounds(leftPos + PANEL_X, topPos + y, 100, height).build());
    }

    private void submit(Action action) {
        // A packet may have arrived between the last screen tick and the click.
        if (!Objects.equals(displayed, menu.data())) {
            refresh();
            return;
        }
        menu.request(action, action == Action.DELETE ? "" : name.getValue().strip());
        refresh();
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        refresh();
    }

    private void refresh() {
        TownHallMenuData next = menu.data();
        if (next == null || (next.equals(displayed) && waiting == menu.pending())) return;
        boolean changed = displayed == null || !Objects.equals(displayed.cityId(), next.cityId());
        boolean replied = waiting && !menu.pending();
        // Count-only updates must not discard the player's draft or confirmation.
        if (changed || replied || !next.cityName().equals(displayed.cityName())) {
            state = next.registered() ? State.REGISTERED : State.UNREGISTERED;
            if (changed) name.setValue("");
        }
        displayed = next;
        waiting = menu.pending();
        updateWidgets();
    }

    private void updateWidgets() {
        boolean editing = state == State.UNREGISTERED || state == State.RENAMING;
        name.visible = editing;
        name.setEditable(editing && !waiting);
        if (!editing && getFocused() == name) setFocused(null);
        show(create, state == State.UNREGISTERED);
        show(rename, state == State.REGISTERED);
        show(delete, state == State.REGISTERED);
        show(save, state == State.RENAMING);
        show(confirm, state == State.CONFIRM_DELETE);
        show(cancel, state == State.RENAMING || state == State.CONFIRM_DELETE);
        boolean allowed = displayed != null && displayed.canManageCity();
        rename.active &= allowed;
        delete.active &= allowed;
        confirm.active &= allowed;
        save.active &= allowed;
        rename.setTooltip(allowed ? null : Tooltip.create(text("founder_only")));
        delete.setTooltip(allowed ? null : Tooltip.create(text("founder_only")));
        create.active &= !name.getValue().isBlank();
        save.active = save.active && !name.getValue().isBlank() && !name.getValue().strip().equals(displayed.cityName());
    }

    private void show(Button button, boolean visible) {
        button.visible = visible;
        button.active = visible && !waiting;
    }

    @Override
    public boolean keyPressed(int key, int scan, int modifiers) {
        if (name.isFocused() && name.visible && key != GLFW.GLFW_KEY_ESCAPE) {
            if (name.keyPressed(key, scan, modifiers) || key != GLFW.GLFW_KEY_TAB) return true;
        }
        return super.keyPressed(key, scan, modifiers);
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        gui.blit(TEXTURE, leftPos, topPos, 0F, 0F, imageWidth, imageHeight, imageWidth, imageHeight);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        int centre = PANEL_X + 50;
        if (state == State.LOADING) {
            gui.drawCenteredString(font, text("loading"), centre, 92, INK);
            return;
        }
        if (!name.visible) {
            String title = displayed.cityName();
            if (font.width(title) > 146) title = font.plainSubstrByWidth(title, 136) + "...";
            gui.drawCenteredString(font, title, imageWidth / 2, 21, 0xFFF1CD);
        }
        if (state == State.CONFIRM_DELETE) {
            gui.drawString(font, text("warning"), 99, 51, 0x942E24, false);
            gui.drawWordWrap(font, text("loss"), 99, 66, 124, INK);
        } else if (displayed.registered()) {
            gui.drawString(font, text("centre"), 99, 46, INK, false);
            drawFitted(gui, displayed.cityCentre().toShortString(), 99, 56, 124);
            gui.fill(99, 66, 223, 67, 0x40795D3B);
            gui.drawString(font, text("founder"), 99, 69, INK, false);
            String founder = displayed.founderName().isBlank() ? text("unknown").getString() : displayed.founderName();
            int width = 120 - font.width(text("founder"));
            int used = Math.min(width, font.width(founder));
            drawFitted(gui, founder, 223 - used, 69, used);
            stat(gui, "halls", displayed.townHallCount(), 80);
            stat(gui, "plots", displayed.plots(), 91);
        }
    }

    private void drawFitted(GuiGraphics gui, String value, int x, int y, int width) {
        float scale = Math.min(1F, (float) width / Math.max(1, font.width(value)));
        gui.pose().pushPose();
        gui.pose().translate(x, y, 0);
        gui.pose().scale(scale, scale, 1);
        gui.drawString(font, value, 0, 0, INK, false);
        gui.pose().popPose();
    }

    private void stat(GuiGraphics gui, String label, int count, int y) {
        gui.drawString(font, text(label), 99, y, INK, false);
        String value = Integer.toString(count);
        gui.drawString(font, value, 223 - font.width(value), y, INK, false);
    }
}
