package net.yumin.discord_record;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.ServerChatEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = DiscordRecord.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PlayerEvents {
    private static boolean serverStopping;

    private static String formatPos(Player player) {
        return String.format(Locale.ROOT, "[%.2f, %.2f, %.2f]", player.getX(), player.getY(), player.getZ());
    }

    private static String getDimensionName(Player player) {
        if (player.level().dimension() == Level.OVERWORLD) return "主世界";
        if (player.level().dimension() == Level.NETHER) return "地獄";
        if (player.level().dimension() == Level.END) return "終界";
        return player.level().dimension().location().getPath();
    }

    private static String getPlayerIP(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return serverPlayer.connection.getRemoteAddress().toString();
        }
        return "未知";
    }

    @SubscribeEvent
    public static void onPlayerJoin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide()) {
            String desc = String.format(
                    "**Name**: %s\n**UUID**: %s\n**IP**: %s\n**Pos**: %s(%s)",
                    player.getScoreboardName(),
                    player.getUUID(),
                    getPlayerIP(player),
                    formatPos(player),
                    getDimensionName(player)
            );

            DiscordWebhook.sendEmbed(
                    Config.joinWebhookUrl,
                    "玩家加入伺服器",
                    desc,
                    0x57F287
            );
        }
    }

    @SubscribeEvent
    public static void onPlayerLeave(PlayerEvent.PlayerLoggedOutEvent event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && !serverStopping) {
            sendLeave(player);
        }
    }

    // 伺服器關閉時，還在線上的玩家不一定會觸發 PlayerLoggedOutEvent，所以在這裡一起送出
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        serverStopping = true;
        event.getServer().getPlayerList().getPlayers().forEach(PlayerEvents::sendLeave);
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        serverStopping = false;
        DiscordWebhook.flush();
    }

    private static void sendLeave(Player player) {
        String desc = String.format(
                "**Name**: %s\n**UUID**: %s\n**Pos**: %s(%s)",
                player.getScoreboardName(),
                player.getUUID(),
                formatPos(player),
                getDimensionName(player)
        );

        DiscordWebhook.sendEmbed(
                Config.leaveWebhookUrl,
                "玩家退出伺服器",
                desc,
                0xED4245
        );
    }

    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof Player player) {
            if (!player.level().isClientSide()) {
                String deathMessage = event.getSource().getLocalizedDeathMessage(player).getString();
                String desc = String.format(
                        "**死者**: %s\n**敘述**: %s\n**位置**: %s(%s)",
                        player.getScoreboardName(),
                        deathMessage,
                        formatPos(player),
                        getDimensionName(player)
                );

                DiscordWebhook.sendEmbed(
                        Config.deathWebhookUrl,
                        "玩家死亡記錄",
                        desc,
                        0xED4245
                );
            }
        }
    }

    @SubscribeEvent
    public static void onServerChat(ServerChatEvent event) {
        String username = event.getUsername();
        String messageText = event.getMessage().getString();

        String formattedMessage = String.format("[%s] %s", username, messageText);
        DiscordWebhook.sendMessage(Config.chatWebhookUrl, formattedMessage);
    }
}