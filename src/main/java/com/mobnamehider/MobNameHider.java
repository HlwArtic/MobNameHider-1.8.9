package com.mobnamehider;

import java.io.File;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = MobNameHider.MODID, name = MobNameHider.NAME, version = MobNameHider.VERSION,
        acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class MobNameHider {
    public static final String MODID = "mobnamehider";
    public static final String NAME = "Mob Name Hider";
    public static final String VERSION = "1.0.0";

    public static KeyBinding keyToggle;
    public static KeyBinding keyOpenGui;

    private static int pendingGui = 0;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Config.init(new File(event.getModConfigurationDirectory(), "mobnamehider.json"));
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        keyToggle = new KeyBinding("Toggle mob name hiding", Keyboard.KEY_NONE, "Mob Name Hider");
        keyOpenGui = new KeyBinding("Open Mob Name Hider menu", Keyboard.KEY_NONE, "Mob Name Hider");
        ClientRegistry.registerKeyBinding(keyToggle);
        ClientRegistry.registerKeyBinding(keyOpenGui);

        MinecraftForge.EVENT_BUS.register(new RenderHandler());
        FMLCommonHandler.instance().bus().register(new TickHandler());
        ClientCommandHandler.instance.registerCommand(new MobNamesCommand());
    }

    /** Ask for the GUI to open once the chat screen has closed. */
    public static void requestGui() {
        pendingGui = 40;
    }

    /** Called every client tick; true when the GUI should be opened right now. */
    public static boolean tickPendingGui(Minecraft mc) {
        if (pendingGui <= 0) {
            return false;
        }
        pendingGui--;
        if (mc.currentScreen == null) {
            pendingGui = 0;
            return true;
        }
        return false;
    }

    public static void chat(String message) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    EnumChatFormatting.GOLD + "[MobNameHider] " + EnumChatFormatting.RESET + message));
        }
    }
}
