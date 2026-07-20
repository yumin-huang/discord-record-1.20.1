package net.yumin.discord_record;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(DiscordRecord.MOD_ID)
public class DiscordRecord {
    public static final String MOD_ID = "discord_record";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DiscordRecord(FMLJavaModLoadingContext context) {
        context.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        MinecraftForge.EVENT_BUS.register(this);
    }
}