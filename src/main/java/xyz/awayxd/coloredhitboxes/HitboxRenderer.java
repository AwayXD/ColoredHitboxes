package xyz.awayxd.coloredhitboxes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;


public class HitboxRenderer
{
    private static final int CHESTPLATE_SLOT = 3;

    public static boolean enabled = true;

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event)
    {
        if (!enabled)
        {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null)
        {
            return;
        }

        float partialTicks = event.partialTicks;

        Entity viewer = mc.getRenderViewEntity() != null ? mc.getRenderViewEntity() : mc.thePlayer;
        double camX = viewer.lastTickPosX + (viewer.posX - viewer.lastTickPosX) * partialTicks;
        double camY = viewer.lastTickPosY + (viewer.posY - viewer.lastTickPosY) * partialTicks;
        double camZ = viewer.lastTickPosZ + (viewer.posZ - viewer.lastTickPosZ) * partialTicks;


        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();
        GlStateManager.disableLighting();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GL11.glLineWidth(1.0F);

        for (Object obj : mc.theWorld.playerEntities)
        {
            EntityPlayer player = (EntityPlayer) obj;
            if (player == mc.thePlayer || player.isDead || player.isInvisible() || isNpc(player))
            {
                continue;
            }

            int color = getTeamColor(player);
            float r = ((color >> 16) & 0xFF) / 255F;
            float g = ((color >> 8) & 0xFF) / 255F;
            float b = (color & 0xFF) / 255F;

            AxisAlignedBB box = getInterpolatedBoundingBox(player, partialTicks).offset(-camX, -camY, -camZ);
            drawBoundingBox(box, r, g, b, 1.0F);
        }

        GlStateManager.enableLighting();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }


    private static AxisAlignedBB getInterpolatedBoundingBox(Entity entity, float partialTicks)
    {
        double x = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * partialTicks;
        double y = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * partialTicks;
        double z = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * partialTicks;

        float halfWidth = entity.width / 2.0F;

        return new AxisAlignedBB(
                x - halfWidth, y, z - halfWidth,
                x + halfWidth, y + entity.height, z + halfWidth);
    }


    // basic antibot, skidded

    private static boolean isNpc(EntityPlayer player)
    {
        if (player.isDead)
        {
            return true;
        }

        String name = player.getName();
        if (name == null || name.trim().isEmpty())
        {
            return true;
        }


        if (player.getHealth() != 20.0F && name.startsWith("\u00A7c"))
        {
            return true;
        }


        if (player.maxHurtTime == 0)
        {
            String displayName = player.getDisplayName().getUnformattedText();

            if (player.getHealth() == 20.0F)
            {
                if (displayName.length() == 10 && displayName.charAt(0) != '\u00A7')
                {
                    return true;
                }

                if (displayName.length() == 12 && player.isPlayerSleeping() && displayName.charAt(0) == '\u00A7')
                {
                    return true;
                }

                if (displayName.length() >= 7 && displayName.charAt(2) == '[' && displayName.charAt(3) == 'N' && displayName.charAt(6) == ']')
                {
                    return true;
                }

                if (name.contains(" "))
                {
                    return true;
                }
            }
            else if (player.isInvisible())
            {
                if (displayName.length() >= 3 && displayName.charAt(0) == '\u00A7' && displayName.charAt(1) == 'c')
                {
                    return true;
                }
            }
        }

        return isMissingFromTabList(player);
    }

    private static boolean isMissingFromTabList(EntityPlayer player)
    {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(mc.thePlayer instanceof EntityPlayerSP))
        {
            return false;
        }

        NetHandlerPlayClient netHandler = mc.thePlayer.sendQueue;
        if (netHandler == null)
        {
            return false;
        }

        NetworkPlayerInfo info = netHandler.getPlayerInfo(player.getGameProfile().getId());
        return info == null;
    }

    private static int getTeamColor(EntityPlayer player)
    {
        ItemStack stack = player.getEquipmentInSlot(CHESTPLATE_SLOT);
        if (stack == null || !(stack.getItem() instanceof ItemArmor))
        {
            return 0xFFFFFF;
        }

        ItemArmor armor = (ItemArmor) stack.getItem();
        if (armor.getArmorMaterial() != ItemArmor.ArmorMaterial.LEATHER || !isDyed(stack))
        {
            return 0xFFFFFF;
        }

        return armor.getColor(stack);
    }

    private static boolean isDyed(ItemStack stack)
    {
        NBTTagCompound tag = stack.getTagCompound();
        return tag != null
                && tag.hasKey("display", 10)
                && tag.getCompoundTag("display").hasKey("color", 3);
    }

    private static void drawBoundingBox(AxisAlignedBB bb, float r, float g, float b, float a)
    {
        GlStateManager.color(r, g, b, a);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer wr = tessellator.getWorldRenderer();

        wr.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION);
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        tessellator.draw();

        wr.begin(GL11.GL_LINE_STRIP, DefaultVertexFormats.POSITION);
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        tessellator.draw();

        wr.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION);
        wr.pos(bb.minX, bb.minY, bb.minZ).endVertex();
        wr.pos(bb.minX, bb.maxY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.minY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.maxY, bb.minZ).endVertex();
        wr.pos(bb.maxX, bb.minY, bb.maxZ).endVertex();
        wr.pos(bb.maxX, bb.maxY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.minY, bb.maxZ).endVertex();
        wr.pos(bb.minX, bb.maxY, bb.maxZ).endVertex();
        tessellator.draw();
    }
}
