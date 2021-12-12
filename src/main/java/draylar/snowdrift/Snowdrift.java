package draylar.snowdrift;

import draylar.snowdrift.logic.SnowTickEventHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;

@Mod("snowdrift")
public class Snowdrift {

    public Snowdrift() {
        MinecraftForge.EVENT_BUS.register(new SnowTickEventHandler());
    }
}
