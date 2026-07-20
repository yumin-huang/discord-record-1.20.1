# Discord Record 📜

![Minecraft Version](https://img.shields.io/badge/Minecraft-1.20.1-brightgreen)
![Forge Version](https://img.shields.io/badge/Forge-47.4.10-blue)
![License](https://img.shields.io/badge/License-All%20Rights%20Reserved-red)

A Minecraft Forge mod designed to track and send server events (player join/leave, chat messages, and player deaths) directly to Discord channels using Webhooks.

---

## 📖 Story & Background

During the first semester of my senior year in high school, I hosted a Minecraft server for my friends. To easily monitor server activities—such as player logins, chat logs, and deaths—without keeping the game open all the time, I developed this mod with the assistance of AI.
Recently, as I began organizing and building my GitHub portfolio, I decided to publish my past projects. Unfortunately, the original source code for this mod was lost. Driven by the desire to preserve this memory and showcase the concept, I recreated this mod from scratch using AI tools once again.

---

## ✨ Features

- 📥 **Player Join / Leave Notifications**: Sends embedded messages containing player name, UUID, IP address, coordinates, and dimension upon joining or leaving.
- 💬 **Chat Logging**: Forwards in-game chat messages directly to a designated Discord channel.
- ☠️ **Death Announcements**: Broadcasts detailed death messages along with player coordinates and dimensions.
- ⚙️ **Customizable Config**: Generates a `.toml` configuration file allowing unique Discord Webhook URLs for each event.

---

## 🛠️ Configuration

After running the mod once, a configuration file will be generated at `config/discord_record-common.toml`. You can assign different Discord Webhook URLs for each specific event:

```toml
# Webhook URL for player join events
joinWebhookUrl = "YOUR_DISCORD_WEBHOOK_URL"

# Webhook URL for player leave events
leaveWebhookUrl = "YOUR_DISCORD_WEBHOOK_URL"

# Webhook URL for player death events
deathWebhookUrl = "YOUR_DISCORD_WEBHOOK_URL"

# Webhook URL for in-game chat events
chatWebhookUrl = "YOUR_DISCORD_WEBHOOK_URL"
```

---

## 🤖 Development & Attribution

This project was developed with **AI assistance**:
- **Concept, Architecture & Requirements**: Yumin
- **Code Generation & Refactoring**: AI (Gemini)
- **Testing, Debugging & Deployment**: Yumin

This repository serves as an AI-recreated version of the original mod, preserved for portfolio and demonstration purposes.
