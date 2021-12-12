package draylar.snowdrift.mixins.plugins;

import draylar.snowdrift.config.Config;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public class BlizzardPrecipitationMixinPlugin extends BlizzardMixinPlugin {
    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return Config.CONFIG.enableBlizzard && Config.CONFIG.constantSnow;
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
        Config.L.info("[Snowdrift] \"Blizzard: Eternal Snowfall\" functionality enabled. Let It Snow!");
    }
}
