package com.mobnamehider.gui;

import com.mobnamehider.Config;
import com.mobnamehider.NameLogic;
import com.mobnamehider.Rule;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/** Main settings screen, opened with /mobnames. */
public class GuiMobNames extends GuiScreen {
    private static final int ROW_H = 14;
    private static final int COL_ON = 26;
    private static final int COL_KIND = 40;
    private static final int RED = 0xFF5555;
    private static final int GREEN = 0x55FF55;
    private static final int GRAY = 0xAAAAAA;
    private static final int WHITE = 0xFFFFFF;

    // State that must survive initGui() being called again (window resize, picker screen)
    private String inputText = "";
    private String minText;
    private String maxText;
    private String newKind = Rule.TYPE;
    private int scroll;
    private String status = "";
    private int statusColor = WHITE;
    private long statusUntil;

    private GuiTextField inputField;
    private GuiTextField minField;
    private GuiTextField maxField;
    private GuiButton btnEnabled;
    private GuiButton btnMode;
    private GuiButton btnPlayers;
    private GuiButton btnStands;
    private GuiButton btnMobs;
    private GuiButton btnCustom;
    private GuiButton btnKind;

    private int panelLeft;
    private int panelW;
    private int colW;
    private int gap;
    private int distRowY;
    private int minX;
    private int maxX;
    private int fieldW;
    private int inputX;
    private int inputY;
    private int inputW;
    private int listLeft;
    private int listRight;
    private int listTop;
    private int listBottom;

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        if (inputField != null) {
            inputText = inputField.getText();
        }
        if (minField != null) {
            minText = minField.getText();
        }
        if (maxField != null) {
            maxText = maxField.getText();
        }
        Config c = Config.get();
        if (minText == null) {
            minText = fmt(c.minDistance);
        }
        if (maxText == null) {
            maxText = fmt(c.maxDistance);
        }

        buttonList.clear();
        gap = 4;
        panelW = Math.min(width - 16, 340);
        panelLeft = (width - panelW) / 2;
        int half = (panelW - gap) / 2;
        colW = (panelW - 2 * gap) / 3;

        int y = 20;
        btnEnabled = new GuiButton(0, panelLeft, y, half, 20, "");
        btnMode = new GuiButton(1, panelLeft + half + gap, y, half, 20, "");
        y += 24;
        btnPlayers = new GuiButton(2, panelLeft, y, colW, 20, "");
        btnStands = new GuiButton(3, panelLeft + colW + gap, y, colW, 20, "");
        btnMobs = new GuiButton(4, panelLeft + 2 * (colW + gap), y, colW, 20, "");
        y += 24;
        distRowY = y;
        btnCustom = new GuiButton(5, panelLeft, y, colW, 20, "");
        fieldW = Math.max(20, colW - 26);
        minX = panelLeft + colW + gap + 24;
        maxX = panelLeft + 2 * (colW + gap) + 24;
        minField = new GuiTextField(20, fontRendererObj, minX, y + 1, fieldW, 18);
        maxField = new GuiTextField(21, fontRendererObj, maxX, y + 1, fieldW, 18);
        minField.setMaxStringLength(8);
        maxField.setMaxStringLength(8);
        minField.setText(minText);
        maxField.setText(maxText);
        y += 24;

        listLeft = panelLeft;
        listRight = panelLeft + panelW;
        listTop = y + 12;
        listBottom = Math.max(listTop + ROW_H + 4, height - 66);

        int iy = height - 50;
        btnKind = new GuiButton(10, panelLeft, iy, 66, 20, "");
        inputX = panelLeft + 70;
        inputY = iy + 1;
        inputW = panelW - 70;
        inputField = new GuiTextField(22, fontRendererObj, inputX, inputY, inputW, 18);
        inputField.setMaxStringLength(120);
        inputField.setText(inputText);

        int by = height - 26;
        int q = (panelW - 3 * gap) / 4;
        buttonList.add(btnEnabled);
        buttonList.add(btnMode);
        buttonList.add(btnPlayers);
        buttonList.add(btnStands);
        buttonList.add(btnMobs);
        buttonList.add(btnCustom);
        buttonList.add(btnKind);
        buttonList.add(new GuiButton(11, panelLeft, by, q, 20, "Add rule"));
        buttonList.add(new GuiButton(12, panelLeft + (q + gap), by, q, 20, "Add looked-at"));
        buttonList.add(new GuiButton(13, panelLeft + 2 * (q + gap), by, q, 20, "Nearby..."));
        buttonList.add(new GuiButton(14, panelLeft + 3 * (q + gap), by, q, 20, "Done"));

        refreshButtons();
        applyDistanceFields();
        clampScroll();
    }

    private void refreshButtons() {
        Config c = Config.get();
        btnEnabled.displayString = "Mod: " + (c.enabled ? "ON" : "OFF");
        btnMode.displayString = Config.HIDE_ALL_EXCEPT.equals(c.mode) ? "Mode: hide all but listed" : "Mode: hide listed";
        btnPlayers.displayString = "Players: " + (c.affectPlayers ? "ON" : "OFF");
        btnStands.displayString = "Stands: " + (c.affectArmorStands ? "ON" : "OFF");
        btnMobs.displayString = "Mobs: " + (c.affectMobs ? "ON" : "OFF");
        btnCustom.displayString = "Only named: " + (c.onlyCustomNamed ? "ON" : "OFF");
        btnKind.displayString = "New: " + Rule.label(newKind);
    }

    private static String hintForButton(int id) {
        switch (id) {
            case 0: return "Master switch for the whole mod";
            case 1: return "Hide listed = hide names matching a rule. Hide all but listed = hide every other name";
            case 2: return "Let the rules affect other players' name tags";
            case 3: return "Let the rules affect armor stands (servers often show mob names / health on them)";
            case 4: return "Let the rules affect all other mobs and animals";
            case 5: return "Only affect entities that have a custom name tag";
            case 10: return "Kind of the new rule: Type (entity id) / Name (contains) / Regex";
            case 11: return "Add the text in the box as a rule (Enter works too)";
            case 12: return "Add the entity type under your crosshair (aim before opening the menu)";
            case 13: return "Pick from entity types and names that are loaded around you";
            case 14: return "Save and close";
            default: return "";
        }
    }

    private static String fmt(double d) {
        if (d == Math.floor(d) && Math.abs(d) < 1.0E9) {
            return String.valueOf((long) d);
        }
        return String.valueOf(d);
    }

    private static Double parseDistance(String s) {
        String t = s.trim();
        if (t.isEmpty()) {
            return 0.0;
        }
        try {
            double d = Double.parseDouble(t);
            if (d < 0 || Double.isNaN(d) || Double.isInfinite(d)) {
                return null;
            }
            return d;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void applyDistanceFields() {
        Config c = Config.get();
        Double mn = parseDistance(minField.getText());
        Double mx = parseDistance(maxField.getText());
        if (mn != null) {
            c.minDistance = mn;
        }
        if (mx != null) {
            c.maxDistance = mx;
        }
        minField.setTextColor(mn != null ? 0xE0E0E0 : RED);
        maxField.setTextColor(mx != null ? 0xE0E0E0 : RED);
    }

    // ---- rules -------------------------------------------------------------------------------

    public boolean hasRule(String kind, String pattern) {
        return Config.get().hasRule(kind, pattern);
    }

    public void addRule(Rule rule) {
        if (Config.get().addRule(rule)) {
            scroll = Math.max(0, Config.get().rules.size() - visibleRows());
            setStatus("Added " + Rule.label(rule.kind).toLowerCase(Locale.ROOT) + " rule: " + rule.pattern, GREEN);
        } else {
            setStatus("That rule is empty or already in the list.", RED);
        }
    }

    /** Used by the picker: puts text into the input box so it can be trimmed before adding. */
    public void prefill(String text, String kind) {
        inputText = text;
        newKind = kind;
    }

    private void addRuleFromInput() {
        String text = inputField.getText().trim();
        if (text.isEmpty()) {
            setStatus("Type something to add first.", RED);
            return;
        }
        Rule rule = new Rule(newKind, text);
        if (rule.isRegexInvalid()) {
            setStatus("That regular expression is not valid.", RED);
            return;
        }
        addRule(rule);
        inputField.setText("");
    }

    private void addLookedAt() {
        EntityLivingBase target = NameLogic.findLookedAt(96.0);
        if (target == null) {
            setStatus("No mob under your crosshair - aim at one before opening the menu.", RED);
            return;
        }
        addRule(new Rule(Rule.TYPE, NameLogic.typeId(target)));
    }

    private void setStatus(String text, int color) {
        status = text;
        statusColor = color;
        statusUntil = System.currentTimeMillis() + 4000L;
    }

    private int visibleRows() {
        return Math.max(0, (listBottom - listTop - 4) / ROW_H);
    }

    private void clampScroll() {
        int max = Math.max(0, Config.get().rules.size() - visibleRows());
        if (scroll > max) {
            scroll = max;
        }
        if (scroll < 0) {
            scroll = 0;
        }
    }

    // ---- GuiScreen ---------------------------------------------------------------------------

    @Override
    public void updateScreen() {
        inputField.updateCursorCounter();
        minField.updateCursorCounter();
        maxField.updateCursorCounter();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (minField != null && maxField != null) {
            applyDistanceFields();
        }
        if (inputField != null) {
            inputText = inputField.getText();
        }
        if (minField != null) {
            minText = minField.getText();
        }
        if (maxField != null) {
            maxText = maxField.getText();
        }
        Config.save();
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        Config c = Config.get();
        switch (button.id) {
            case 0:
                c.enabled = !c.enabled;
                break;
            case 1:
                c.mode = Config.HIDE_ALL_EXCEPT.equals(c.mode) ? Config.HIDE_LISTED : Config.HIDE_ALL_EXCEPT;
                break;
            case 2:
                c.affectPlayers = !c.affectPlayers;
                break;
            case 3:
                c.affectArmorStands = !c.affectArmorStands;
                break;
            case 4:
                c.affectMobs = !c.affectMobs;
                break;
            case 5:
                c.onlyCustomNamed = !c.onlyCustomNamed;
                break;
            case 10:
                newKind = Rule.nextKind(newKind);
                break;
            case 11:
                addRuleFromInput();
                break;
            case 12:
                addLookedAt();
                break;
            case 13:
                mc.displayGuiScreen(new GuiPicker(this));
                return;
            case 14:
                mc.displayGuiScreen(null);
                return;
            default:
                break;
        }
        Config.save();
        refreshButtons();
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            super.keyTyped(typedChar, keyCode);
            return;
        }
        boolean enter = keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER;
        if (inputField.isFocused()) {
            if (enter) {
                addRuleFromInput();
            } else {
                inputField.textboxKeyTyped(typedChar, keyCode);
            }
            return;
        }
        if (minField.isFocused()) {
            if (enter) {
                minField.setFocused(false);
            } else {
                minField.textboxKeyTyped(typedChar, keyCode);
                applyDistanceFields();
            }
            return;
        }
        if (maxField.isFocused()) {
            if (enter) {
                maxField.setFocused(false);
            } else {
                maxField.textboxKeyTyped(typedChar, keyCode);
                applyDistanceFields();
            }
            return;
        }
        super.keyTyped(typedChar, keyCode);
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        inputField.mouseClicked(mouseX, mouseY, mouseButton);
        minField.mouseClicked(mouseX, mouseY, mouseButton);
        maxField.mouseClicked(mouseX, mouseY, mouseButton);
        if (mouseButton != 0) {
            return;
        }
        if (mouseX < listLeft || mouseX >= listRight || mouseY < listTop + 2 || mouseY >= listBottom) {
            return;
        }
        List<Rule> rules = Config.get().rules;
        int row = (mouseY - listTop - 2) / ROW_H;
        int idx = scroll + row;
        if (row >= visibleRows() || idx >= rules.size()) {
            return;
        }
        Rule r = rules.get(idx);
        int onEnd = listLeft + 4 + COL_ON;
        int kindEnd = onEnd + COL_KIND;
        if (mouseX >= listRight - 20) {
            rules.remove(idx);
            clampScroll();
        } else if (mouseX >= listRight - 44) {
            r.matchCase = !r.matchCase;
        } else if (mouseX < onEnd) {
            r.enabled = !r.enabled;
        } else if (mouseX < kindEnd) {
            r.kind = Rule.nextKind(r.kind);
        } else {
            return;
        }
        Config.save();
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

    private String hintForColumn(int mouseX) {
        if (mouseX >= listRight - 20) {
            return "Remove this rule";
        }
        if (mouseX >= listRight - 44) {
            return "Aa = match upper/lower case (Name and Regex rules only)";
        }
        if (mouseX < listLeft + 4 + COL_ON) {
            return "Click to enable / disable this rule";
        }
        if (mouseX < listLeft + 4 + COL_ON + COL_KIND) {
            return "Click to change kind: Type (entity id) / Name (contains text) / Regex";
        }
        return "";
    }

    private String placeholder() {
        if (Rule.NAME.equals(newKind)) {
            return "text inside the name, e.g. Lv or Boss";
        }
        if (Rule.REGEX.equals(newKind)) {
            return "regular expression, e.g. ^\\[Lv\\d+\\]";
        }
        return "entity id, e.g. Zombie, Creeper, ArmorStand";
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Mob Name Hider", width / 2, 7, WHITE);
        drawString(fontRendererObj, "Min", panelLeft + colW + gap + 3, distRowY + 6, GRAY);
        drawString(fontRendererObj, "Max", panelLeft + 2 * (colW + gap) + 3, distRowY + 6, GRAY);

        List<Rule> rules = Config.get().rules;
        int visible = visibleRows();
        String hint = "";

        drawString(fontRendererObj, fontRendererObj.trimStringToWidth(
                "Rules (" + rules.size() + ") - a name is affected if any enabled rule matches", panelW),
                listLeft, listTop - 11, GRAY);
        drawRect(listLeft, listTop, listRight, listBottom, 0x90000000);

        if (rules.isEmpty()) {
            drawCenteredString(fontRendererObj, "No rules yet - add one below", width / 2, listTop + 6, 0x777777);
        }

        int patLeft = listLeft + 4 + COL_ON + COL_KIND;
        int patW = Math.max(10, listRight - 48 - patLeft);
        for (int i = 0; i < visible; i++) {
            int idx = scroll + i;
            if (idx >= rules.size()) {
                break;
            }
            Rule r = rules.get(idx);
            int ry = listTop + 2 + i * ROW_H;
            boolean over = mouseX >= listLeft && mouseX < listRight && mouseY >= ry && mouseY < ry + ROW_H;
            if (over) {
                drawRect(listLeft + 1, ry, listRight - 7, ry + ROW_H - 1, 0x40FFFFFF);
                hint = hintForColumn(mouseX);
            }
            int ty = ry + 3;
            drawString(fontRendererObj, r.enabled ? "ON" : "OFF", listLeft + 4, ty, r.enabled ? GREEN : RED);
            drawString(fontRendererObj, Rule.label(r.kind), listLeft + 4 + COL_ON, ty, r.enabled ? 0xFFD700 : 0x777777);
            int patColor = !r.enabled ? 0x777777 : (r.isRegexInvalid() ? RED : WHITE);
            drawString(fontRendererObj, fontRendererObj.trimStringToWidth(r.pattern, patW), patLeft, ty, patColor);
            drawString(fontRendererObj, "Aa", listRight - 42, ty, r.matchCase ? GREEN : 0x666666);
            drawString(fontRendererObj, "X", listRight - 16, ty, RED);
        }

        if (visible > 0 && rules.size() > visible) {
            int trackTop = listTop + 2;
            int trackH = listBottom - listTop - 4;
            drawRect(listRight - 5, trackTop, listRight - 2, trackTop + trackH, 0x60000000);
            int thumbH = Math.max(10, trackH * visible / rules.size());
            int maxScroll = rules.size() - visible;
            int thumbY = trackTop + (trackH - thumbH) * scroll / maxScroll;
            drawRect(listRight - 5, thumbY, listRight - 2, thumbY + thumbH, 0xFFAAAAAA);
        }

        inputField.drawTextBox();
        minField.drawTextBox();
        maxField.drawTextBox();
        if (!inputField.isFocused() && inputField.getText().isEmpty()) {
            drawString(fontRendererObj, fontRendererObj.trimStringToWidth(placeholder(), inputW - 8),
                    inputX + 4, inputY + 5, 0x666666);
        }

        super.drawScreen(mouseX, mouseY, partialTicks);

        for (Object o : buttonList) {
            GuiButton b = (GuiButton) o;
            if (b.isMouseOver()) {
                hint = hintForButton(b.id);
            }
        }
        if (mouseX >= minX && mouseX < minX + fieldW && mouseY >= distRowY + 1 && mouseY < distRowY + 19) {
            hint = "Hide only when the mob is at least this many blocks away (0 = no minimum)";
        }
        if (mouseX >= maxX && mouseX < maxX + fieldW && mouseY >= distRowY + 1 && mouseY < distRowY + 19) {
            hint = "Hide only when the mob is at most this many blocks away (0 = no maximum)";
        }

        boolean showStatus = System.currentTimeMillis() < statusUntil;
        String line = showStatus ? status : hint;
        drawString(fontRendererObj, fontRendererObj.trimStringToWidth(line, panelW),
                panelLeft, listBottom + 4, showStatus ? statusColor : GRAY);
    }
}
