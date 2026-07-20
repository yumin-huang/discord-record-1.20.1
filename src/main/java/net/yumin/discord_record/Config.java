package net.yumin.discord_record;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@Mod.EventBusSubscriber(modid = DiscordRecord.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class Config {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    private static final ForgeConfigSpec.ConfigValue<String> JOIN_WEBHOOK_URL = BUILDER
            .comment("玩家加入伺服器時發送的 Discord Webhook 網址")
            .define("joinWebhookUrl", "");

    private static final ForgeConfigSpec.ConfigValue<String> LEAVE_WEBHOOK_URL = BUILDER
            .comment("玩家離開伺服器時發送的 Discord Webhook 網址")
            .define("leaveWebhookUrl", "");

    private static final ForgeConfigSpec.ConfigValue<String> DEATH_WEBHOOK_URL = BUILDER
            .comment("玩家死亡時發送的 Discord Webhook 網址")
            .define("deathWebhookUrl", "");

    private static final ForgeConfigSpec.ConfigValue<String> CHAT_WEBHOOK_URL = BUILDER
            .comment("玩家聊天時發送的 Discord Webhook 網址")
            .define("chatWebhookUrl", "");

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    public static String joinWebhookUrl;
    public static String leaveWebhookUrl;
    public static String deathWebhookUrl;
    public static String chatWebhookUrl;

    @SubscribeEvent
    static void onLoad(final ModConfigEvent event) {
        joinWebhookUrl = JOIN_WEBHOOK_URL.get();
        leaveWebhookUrl = LEAVE_WEBHOOK_URL.get();
        deathWebhookUrl = DEATH_WEBHOOK_URL.get();
        chatWebhookUrl = CHAT_WEBHOOK_URL.get();
    }
}