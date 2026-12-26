# Discord Record

A Minecraft Forge mod that sends player joins, leaves, deaths and chat messages from a server to Discord.

For Minecraft 1.20.1 and Forge 47.

## Installation

1. Download the ready-made `.jar` file from the [latest release](https://github.com/yumin-huang/discord-record-1.20.1/releases/latest). There is nothing to build.
2. Put it in the `mods` folder of the server. Players do not need it.
3. Start the server once to create the config file, then fill in the webhook URLs.

To get a webhook URL, open the settings of a Discord channel and go to Integrations > Webhooks.

## What is sent

| Event | Content | Format |
|---|---|---|
| Join | Name, UUID, IP address, position, dimension | Embed |
| Leave | Name, UUID, position, dimension | Embed |
| Death | Name, death message, position, dimension | Embed |
| Chat | Name, message | Plain text |

The titles and labels are in Traditional Chinese.

## Configuration

The file is `config/discord_record-common.toml`. Each event has its own URL, so events can go to different channels or share one. An event with an empty URL is not sent. Restart the server after changing the file.

| Option | Event |
|---|---|
| `joinWebhookUrl` | Join |
| `leaveWebhookUrl` | Leave |
| `deathWebhookUrl` | Death |
| `chatWebhookUrl` | Chat |

Keep the URLs private. Anyone who has one can post in that channel. Do not include this file when you share a modpack.

## How messages are sent

- Each URL has its own queue and sends one message at a time, so the order is kept.
- When Discord asks the mod to slow down (HTTP 429), it waits as long as Discord says and tries again, up to 5 attempts.
- Up to 1,000 messages can wait for each URL. Beyond that, the oldest is dropped.
- When the server stops, players who are still online are recorded as leaving, and the server waits up to 5 seconds for the remaining messages.
- Mentions such as `@everyone` in chat are shown as text and do not notify anyone.

## Changelog

What changed in each version is listed in [CHANGELOG.md](CHANGELOG.md).

## For developers

Only needed if you want to change the code. To use the mod, use the download above.

With JDK 17 installed, run `./gradlew build`. The `.jar` file is saved in `build/libs`.

## License

You may download this mod and use it on your own servers. All other rights reserved.
