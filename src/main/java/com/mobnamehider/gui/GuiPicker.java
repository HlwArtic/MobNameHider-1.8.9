package com.mobnamehider.gui;

import com.mobnamehider.NameLogic;
import com.mobnamehider.Rule;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Lists the entity types and names that are currently loaded around you, to pick from. */
public class GuiPicker extends GuiScreen {
    private static final int ROW_H = 14;
    private static final double RADIUS = 64.0;
    private static final int MAX_ENTRIES = 300;

    private static class Entry {
        final String text;
        final int count;

        Entry(String text, int count) {
            this.text = text;
            this.count = count;
        }
    }

    private final GuiMobNames parent;
    private final List<Entry> types = new ArrayList<Entry>();
    private final List<Entry> names = new ArrayList<Entry>();
    private boolean typesTab = true;
    private int scroll;

    private int panelLeft;
    private int panelW;
    private int listTop;
    private int listBottom;
    private GuiButton btnTypes;
    private GuiButton btnNames;

    public GuiPicker(GuiMobNames parent) {
        this.parent = parent;
        collect();
    }

    private static void inc(Map<String, Integer> map, String key) {
        Integer v = map.get(key);
        map.put(key, v == null ? 1 : v + 1);
    }

    private static void fill(List<Entry> target, Map<String, Integer> counts) {
        target.clear();
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            target.add(new Entry(e.getKey(), e.getValue()));
        }
        Collections.sort(target, new Comparator<Entry>() {
            @Override
            public int compare(Entry a, Entry b) {
                if (a.count != b.count) {
                    return b.count - a.count;
                }
                return a.text.compareToIgnoreCase(b.text);
            }
        });
        while (target.size() > MAX_ENTRIES) {
            target.remove(target.size() - 1);
        }
    }

    private void collect() {
        Minecraft mc = Minecraft.getMinecraft();
        types.clear();
        names.clear();
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        Map<String, Integer> typeCount = new HashMap<String, Integer>();
        Map<String, Integer> nameCount = new HashMap<String, Integer>();
        for (Object o : mc.theWorld.loadedEntityList) {
            if (!(o instanceof EntityLivingBase) || o == mc.thePlayer) {
                continue;
            }
            EntityLivingBase e = (EntityLivingBase) o;
            if (mc.thePlayer.getDistanceToEntity(e) > RADIUS) {
                continue;
            }
            inc(typeCount, NameLogic.typeId(e));
            if (e instanceof EntityPlayer || e.hasCustomName()) {
                String n = NameLogic.plainName(e).trim();
                if (!n.isEmpty()) {
                    inc(nameCount, n);
                }
            }
        }
        fill(types, typeCount);
        fill(names, nameCount);
    }

    private List<Entry> current() {
        return typesTab ? types : names;
    }

    private int visibleRows() {
        return Math.max(0, (listBottom - listTop - 4) / ROW_H);
    }

    private void clampScroll() {
        int max = Math.max(0, current().size() - visibleRows());
        if (scroll > max) {
            scroll = max;
        }
        if (scroll < 0) {
            scroll = 0;
        }
    }

    @Override
    public void initGui() {
        buttonList.clear();
        panelW = Math.min(width - 16, 340);
        panelLeft = (width - panelW) / 2;
        int gap = 4;
        int third = (panelW - 2 * gap) / 3;
        btnTypes = new GuiButton(0, panelLeft, 20, third, 20, "Entity types");
        btnNames = new GuiButton(1, panelLeft + third + gap, 20, third, 20, "Names");
        buttonList.add(btnTypes);
        buttonList.add(btnNames);
        buttonList.add(new GuiButton(2, panelLeft + 2 * (third + gap), 20, third, 20, "Refresh"));
        buttonList.add(new GuiButton(3, panelLeft, height - 26, panelW, 20, "Back"));
        listTop = 56;
        listBottom = Math.max(listTop + ROW_H + 4, height - 44);
        updateTabButtons();
        clampScroll();
    }

    private void updateTabButtons() {
        btnTypes.enabled = !typesTab;
        btnNames.enabled = typesTab;
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case 0:
                typesTab = true;
                scroll = 0;
                updateTabButtons();
                break;
            case 1:
                typesTab = false;
                scroll = 0;
                updateTabButtons();
                break;
            case 2:
                collect();
                clampScroll();
                break;
            case 3:
                mc.displayGuiScreen(parent);
                break;
            default:
                break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) {
            return;
        }
        if (mouseX < panelLeft || mouseX >= panelLeft + panelW || mouseY < listTop + 2 || mouseY >= listBottom) {
            return;
        }
        int row = (mouseY - listTop - 2) / ROW_H;
        int idx = scroll + row;
        List<Entry> list = current();
        if (row >= visibleRows() || idx >= list.size()) {
            return;
        }
        Entry entry = list.get(idx);
        if (typesTab) {
            parent.addRule(new Rule(Rule.TYPE, entry.text));
        } else {
            parent.prefill(entry.text, Rule.NAME);
            mc.displayGuiScreen(parent);
        }
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            scroll += wheel > 0 ? -1 : 1;
            clampScroll();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Nearby mobs (within " + (int) RADIUS + " blocks)", width / 2, 7, 0xFFFFFF);
        drawRect(panelLeft, listTop, panelLeft + panelW, listBottom, 0x90000000);

        List<Entry> list = current();
        if (list.isEmpty()) {
            drawCenteredString(fontRendererObj, typesTab ? "Nothing loaded nearby" : "No named entities nearby",
                    width / 2, listTop + 6, 0x777777);
        }
        int visible = visibleRows();
        for (int i = 0; i < visible; i++) {
            int idx = scroll + i;
            if (idx >= list.size()) {
                break;
            }
            Entry entry = list.get(idx);
            int ry = listTop + 2 + i * ROW_H;
            boolean over = mouseX >= panelLeft && mouseX < panelLeft + panelW && mouseY >= ry && mouseY < ry + ROW_H;
            if (over) {
                drawRect(panelLeft + 1, ry, panelLeft + panelW - 1, ry + ROW_H - 1, 0x40FFFFFF);
            }
            boolean added = typesTab && parent.hasRule(Rule.TYPE, entry.text);
            String right = (added ? "added  " : "") + "x" + entry.count;
            int rightW = fontRendererObj.getStringWidth(right);
            drawString(fontRendererObj, fontRendererObj.trimStringToWidth(entry.text, panelW - rightW - 16),
                    panelLeft + 4, ry + 3, added ? 0x55FF55 : 0xFFFFFF);
            drawString(fontRendererObj, right, panelLeft + panelW - rightW - 8, ry + 3, added ? 0x55FF55 : 0xAAAAAA);
        }

        String hint = typesTab ? "Click a type to add it as a Type rule"
                : "Click a name to copy it into the input box (trim it, then press Add)";
        drawString(fontRendererObj, fontRendererObj.trimStringToWidth(hint, panelW), panelLeft, listBottom + 4, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
