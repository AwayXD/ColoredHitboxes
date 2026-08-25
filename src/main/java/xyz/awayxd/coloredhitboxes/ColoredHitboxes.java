package xyz.awayxd.coloredhitboxes;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import xyz.awayxd.coloredhitboxes.commands.CommandHitboxes;

@Mod(modid = ColoredHitboxes.MODID, name = ColoredHitboxes.NAME, version = ColoredHitboxes.VERSION)
public class ColoredHitboxes
{
    public static final String MODID = "coloredhitboxes";
    public static final String NAME = "Colored Hitboxes";
    public static final String VERSION = "1.0";

    @EventHandler
    public void init(FMLInitializationEvent event)
    {
        MinecraftForge.EVENT_BUS.register(new HitboxRenderer());
        ClientCommandHandler.instance.registerCommand(new CommandHitboxes());
    }
}
