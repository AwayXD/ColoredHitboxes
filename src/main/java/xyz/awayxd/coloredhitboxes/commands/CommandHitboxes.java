package xyz.awayxd.coloredhitboxes.commands;

import net.minecraft.client.Minecraft;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import xyz.awayxd.coloredhitboxes.HitboxRenderer;


public class CommandHitboxes extends CommandBase
{
    @Override
    public String getCommandName()
    {
        return "hitboxes";
    }

    @Override
    public String getCommandUsage(ICommandSender sender)
    {
        return "/hitboxes - toggles colored hitboxes on/off";
    }

    @Override
    public int getRequiredPermissionLevel()
    {
        return 0;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args)
    {
        HitboxRenderer.enabled = !HitboxRenderer.enabled;

        String status = HitboxRenderer.enabled
                ? EnumChatFormatting.GREEN + "enabled"
                : EnumChatFormatting.RED + "disabled";

        Minecraft.getMinecraft().thePlayer.addChatMessage(
                new ChatComponentText(EnumChatFormatting.DARK_GRAY + "[" + EnumChatFormatting.DARK_PURPLE + "AwayTils" + EnumChatFormatting.DARK_GRAY +  "] "
                        + EnumChatFormatting.RESET + "Hitboxes " + status));
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender)
    {
        return true;
    }
}
