package com.mobnamehider;

import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Cancels the name-tag rendering of entities that match the rules. */
public class RenderHandler {
    @SubscribeEvent
    public void onRenderNameTag(RenderLivingEvent.Specials.Pre<EntityLivingBase> event) {
        if (NameLogic.shouldHide(event.entity)) {
            event.setCanceled(true);
        }
    }
}
