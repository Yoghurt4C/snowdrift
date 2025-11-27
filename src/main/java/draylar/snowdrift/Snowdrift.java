package draylar.snowdrift;

import draylar.omegaconfig.OmegaConfig;
import draylar.snowdrift.config.ModConfig;
import draylar.snowdrift.logic.SnowTickEventHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.ModificationPhase;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.SpawnSettings;
import net.minecraft.world.dimension.DimensionOptions;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Snowdrift implements ModInitializer {

    public static final String MODID = "snowdrift";
    public static final Logger LOGGER = LogManager.getLogger(MODID);
    public static final ModConfig CONFIG = OmegaConfig.register(ModConfig.class);

    @Override
    public void onInitialize() {
        if (CONFIG.enableBlizzard) {
            BiomeModifications.create(id("blizzard"))
                    .add(ModificationPhase.REPLACEMENTS,
                            biome -> biome.canGenerateIn(DimensionOptions.OVERWORLD),
                            biome -> {
                                biome.getWeather().setTemperature(0.0f);
                                biome.getWeather().setPrecipitation(true);
                                biome.getWeather().setTemperatureModifier(Biome.TemperatureModifier.NONE);

                                biome.getSpawnSettings().addSpawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.POLAR_BEAR, 60, 1, 3));
                                biome.getSpawnSettings().addSpawn(SpawnGroup.CREATURE, new SpawnSettings.SpawnEntry(EntityType.STRAY, 60, 1, 3));
                            });
        }
        SnowTickEventHandler.init();
    }

    public static Identifier id(String name) {
        return new Identifier(MODID, name);
    }
}
