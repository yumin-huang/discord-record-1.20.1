# Changelog

## 0.2 - 2026-12-26

Purpose: fix problems found while reading the code again, and make the mod usable by other people.

| Change | Why |
|---|---|
| Mentions in chat no longer notify anyone | A player could type `@everyone` in the game and notify the whole Discord server |
| Webhook URLs are no longer written to the log | Anyone who has the URL can post in the channel |
| Messages are sent in order, and sent again when Discord asks to slow down | Messages were lost or out of order when many were sent at once |
| When the server stops, the players still online are recorded as leaving, and the server waits up to 5 seconds for unsent messages | These players were never recorded as leaving, and the last messages could be lost |
| Marked as only needed on the server | Players without the mod could see the server as incompatible in the server list |
| Removed a Java path that only existed on the author's computer | The mod could not be built anywhere else |
| Added automatic builds on GitHub, with a download for each release | Users no longer need to build the mod themselves |

The config file and the content of the messages are unchanged.

## 0.1 - 2026-07-20

The first version on GitHub. It was written again because the source code of the original mod was lost.

- Sends player joins, leaves, deaths and chat messages to Discord
- A separate webhook URL for each event
