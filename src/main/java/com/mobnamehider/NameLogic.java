package com.mobnamehider;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;

/** The decision logic: should this entity's name tag be hidden? */
public final class NameLogic {
    private NameLogic() {
    }

    /** Entity id as used by rules of kind TYPE (Zombie, Creeper, ArmorStand, ...). Players are "Player". */
    public static String typeId(Entity e) {
        if (e instanceof EntityPlayer) {
            return "Player";
        }
        String id = EntityList.getEntityString(e);
        if (id == null) {
            id = e.getClass().getSimpleName();
        }
        return id;
    }

    /** The name without colour codes (custom name if it has one, otherwise the default name). */
    public static String plainName(Entity e) {
        String s = e.getName();
        if (s == null) {
            return "";
        }
        String stripped = EnumChatFormatting.getTextWithoutFormattingCodes(s);
        return stripped == null ? "" : stripped;
    }

    public static boolean shouldHide(EntityLivingBase e) {
        Config c = Config.get();
        if (e == null || !c.enabled) {
            return false;
        }

        boolean isPlayer = e instanceof EntityPlayer;
        if (isPlayer) {
            if (!c.affectPlayers) {
                return false;
            }
        } else if (e instanceof EntityArmorStand) {
            if (!c.affectArmorStands) {
                return false;
            }
        } else if (!c.affectMobs) {
            return false;
        }

        if (c.onlyCustomNamed && !isPlayer && !e.hasCustomName()) {
            return false;
        }

        if (c.minDistance > 0 || c.maxDistance > 0) {
            EntityPlayerSP me = Minecraft.getMinecraft().thePlayer;
            if (me != null) {
                double d = me.getDistanceToEntity(e);
                if (c.minDistance > 0 && d < c.minDistance) {
                    return false;
                }
                if (c.maxDistance > 0 && d > c.maxDistance) {
                    return false;
                }
            }
        }

        boolean matched = false;
        if (!c.rules.isEmpty()) {
            String type = typeId(e);
            String name = null;
            for (int i = 0; i < c.rules.size(); i++) {
                Rule r = c.rules.get(i);
                if (r == null || !r.enabled) {
                    continue;
                }
                if (name == null && !Rule.TYPE.equals(r.kind)) {
                    name = plainName(e);
                }
                if (r.matches(type, name)) {
                    matched = true;
                    break;
                }
            }
        }
        return Config.HIDE_ALL_EXCEPT.equals(c.mode) ? !matched : matched;
    }

    /** The living entity under the crosshair (up to range blocks away), or null. */
    public static EntityLivingBase findLookedAt(double range) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP me = mc.thePlayer;
        if (me == null || mc.theWorld == null) {
            return null;
        }
        Vec3 start = me.getPositionEyes(1.0F);
        Vec3 look = me.getLook(1.0F);
        Vec3 end = start.addVector(look.xCoord * range, look.yCoord * range, look.zCoord * range);

        EntityLivingBase best = null;
        double bestDist = Double.MAX_VALUE;
        for (Object o : mc.theWorld.loadedEntityList) {
            if (!(o instanceof EntityLivingBase) || o == me) {
                continue;
            }
            EntityLivingBase e = (EntityLivingBase) o;
            float border = e.getCollisionBorderSize();
            AxisAlignedBB box = e.getEntityBoundingBox().expand(border, border, border);
            double d;
            if (box.isVecInside(start)) {
                d = 0.0;
            } else {
                MovingObjectPosition hit = box.calculateIntercept(start, end);
                if (hit == null) {
                    continue;
                }
                d = start.distanceTo(hit.hitVec);
            }
            if (d < bestDist) {
                bestDist = d;
                best = e;
            }
        }
        return best;
    }
}
