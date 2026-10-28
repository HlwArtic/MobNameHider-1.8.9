package com.mobnamehider;

import com.mobnamehider.gui.GuiMobNames;
import net.minecraft.client.Minecraft;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/** Key bindings, and opening the GUI after a chat command (the chat screen closes itself first). */
public class TickHandler {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();

        while (MobNameHider.keyToggle.isPressed()) {
            Config c = Config.get();
            c.enabled = !c.enabled;
            Config.save();
            if (c.chatFeedback) {
                MobNameHider.chat("Name hiding is now "
                        + (c.enabled ? EnumChatFormatting.GREEN + "ON" : EnumChatFormatting.RED + "OFF"));
            }
        }
        while (MobNameHider.keyOpenGui.isPressed()) {
            MobNameHider.requestGui();
        }

        if (MobNameHider.tickPendingGui(mc)) {
            mc.displayGuiScreen(new GuiMobNames());
        }
    }
}
