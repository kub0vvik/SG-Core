<div align="center">
  <h1>SG-Core</h1>
  <strong>A modular Minecraft server core plugin.</strong>
  <br>
  Powerful tools, administration features and utilities in one plugin.
</div>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.11-green?style=for-the-badge&logo=minecraft&logoColor=white" alt="Minecraft 1.21.11">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21">
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle">
  <img src="https://img.shields.io/badge/Platform-Spigot%20%2F%20Paper-blue?style=for-the-badge" alt="Spigot / Paper">
</p>

<p align="center">
  <a href="#polski">🇵🇱 Polski</a> ·
  <a href="#english">🇬🇧 English</a>
</p>

---

<a id="polski"></a>
<details open>
<summary><strong>🇵🇱 Polski</strong></summary>

## 📖 O projekcie

**SGCore** to modularny plugin typu Core przeznaczony dla serwerów Minecraft.

Jego celem jest dostarczenie najważniejszych narzędzi administracyjnych, systemów zarządzania graczami oraz funkcji ułatwiających codzienne zarządzanie serwerem.

Projekt stawia na modularność, przejrzysty kod i możliwość dostosowania poszczególnych funkcji do potrzeb serwera.

## ✨ Funkcje

- **System administracyjny** – narzędzia do zarządzania serwerem i graczami.
- **Teleportacja** – TPA, teleportacja administracyjna i opóźnienia teleportacji.
- **System domów** – limit domów zależny od permisji:
  - `sgcore.homes.unlimited` – nielimitowana liczba domów,
  - `sgcore.homes.<liczba>` – określona liczba domów.
- **System HelpOP** – zgłoszenia graczy do administracji z możliwością wysyłania wiadomości na skonfigurowany webhook Discord. Powiadomienia dla administracji: `sgcore.helpop.notify`.
- **CombatLog** – ochrona przed ucieczką z walki poprzez wylogowanie.
- **Vanish** – ukrywanie administracji przed innymi graczami.
- **Zarządzanie czatem** – kontrola globalnego czatu i wiadomości broadcast.
- **GUI** – interfejs administracyjny oparty na ekwipunku.
- **Cooldown Manager** – zarządzanie czasem odnowienia komend.
- **ConfigManager** – konfigurowalne wiadomości, ustawienia i elementy GUI.
- **SQLite** – trwałe przechowywanie danych obsługiwanych systemów.

## 📋 Komendy

Poniższa lista odzwierciedla komendy i permisje opisane w dokumentacji projektu. W przypadku zmian w kodzie należy odpowiednio zaktualizować tę tabelę.

### 🛡️ Komendy administracyjne

| Komenda | Opis | Permisja |
|:---|:---|:---|
| `/sgcore` | Główne menu zarządzania pluginem | `sgcore.root` |
| `/fly` | Włącza/wyłącza latanie | `sgcore.mod` |
| `/gm` | Zmienia tryb gry | `sgcore.mod` |
| `/god` | Włącza/wyłącza nieśmiertelność | `sgcore.mod` |
| `/bc` | Wysyła wiadomość broadcast | `sgcore.admin.bc` |
| `/chat` | Zarządza globalnym czatem | `sgcore.mod` |
| `/vanish` | Włącza/wyłącza vanish | `sgcore.vanish` (`sgcore.vanish.see` pozwala widzieć ukrytych graczy) |
| `/tp` | Teleportuje do gracza | `sgcore.tp` |
| `/tphere` | Przywołuje gracza do siebie | `sgcore.tphere` |
| `/tpall` | Teleportuje wszystkich graczy | `sgcore.tpall` |
| `/setspawn` | Ustawia punkt spawnu | `sgcore.setspawn` |
| `/time` | Zmienia czas na serwerze | `sgcore.mod` |
| `/ping` | Wyświetla informacje sieciowe o graczu | `sgcore.ping` |
| `/invsee` | Wyświetla ekwipunek gracza | `sgcore.mod` |
| `/speed` | Zmienia prędkość poruszania się lub latania | `sgcore.mod` |

### 👤 Komendy dla graczy

| Komenda | Opis | Permisja |
|:---|:---|:---|
| `/feed` | Przywraca głód | `sgcore.player.feed` |
| `/heal` | Przywraca zdrowie | `sgcore.player.heal` |
| `/tpa` | Wysyła prośbę o teleportację | `sgcore.tpa` |
| `/tpaccept` | Akceptuje prośbę o teleportację | `sgcore.tpaccept` |
| `/tpdeny` | Odrzuca prośbę o teleportację | `sgcore.tpadeny` |
| `/toggletpa` | Zarządza otrzymywaniem próśb TPA | `sgcore.toggletpa` |
| `/spawn` | Teleportuje na spawn | `sgcore.spawn` |
| `/rtp` | Losowa teleportacja | `sgcore.rtp` |
| `/anvil` | Otwiera kowadło | `sgcore.anvil` |
| `/wb` | Otwiera stół rzemieślniczy | `sgcore.workbench` |
| `/ec` | Otwiera enderchest | `sgcore.ec` |
| `/helpop` | Wysyła wiadomość do administracji | `sgcore.helpop` |
| `/ignore` | Ignoruje danego gracza | `sgcore.ignore` |
| `/ignorelist` | Wyświetla listę ignorowanych graczy | `sgcore.ignorelist` |
| `/msg` | Wysyła wiadomość prywatną do gracza | `sgcore.msg` |
| `/reply` | Odpowiada na ostatnią wiadomość prywatną | `sgcore.reply` |
| `/sethome` | Zapisuje miejsce jako dom | `sgcore.home.set` |
| `/homes` | Wyświetla listę zapisanych domów | `sgcore.homes` |
| `/home` | Teleportuje do zapisanego domu | `sgcore.home` |
| `/delhome` | Usuwa zapisany dom | `sgcore.home.delete` |
| `/help` | Wyświetla pomoc dotyczącą komend | Brak przypisanej permisji |

### ℹ️ Informacje o permisjach

- `sgcore.mod` jest wspólną permisją dla wybranych komend moderacyjnych.
- `sgcore.homes.unlimited` zapewnia nielimitowaną liczbę domów.
- `sgcore.homes.<liczba>` określa limit domów, np. `sgcore.homes.3`.
- `sgcore.vanish.see` pozwala widzieć graczy korzystających z vanish.

Dostępność komend i wymagane permisje mogą zależeć od aktualnej wersji pluginu oraz konfiguracji serwera.

## 📥 Instalacja

1. Pobierz najnowszą wersję z [GitHub Releases](https://github.com/kub0vvik/SG-Core/releases).
2. Umieść plik `.jar` w folderze `plugins` serwera.
3. Uruchom ponownie serwer.
4. Skonfiguruj pliki wygenerowane w folderze `plugins/SGCore`.

## 🛠️ Wymagania

- Minecraft 1.21.11
- Java 21
- Spigot / Paper

## 🔨 Budowanie projektu

Sklonuj repozytorium:

```bash
git clone https://github.com/kub0vvik/SG-Core.git
cd SG-Core
```

Zbuduj plugin:

```bash
./gradlew clean shadowJar
```

**Windows:**

```bat
gradlew.bat clean shadowJar
```

Gotowy plik JAR znajdziesz w:

```text
build/libs/
```

## 📜 Changelog

Historia zmian projektu.

### [Unreleased]

- Planowane nowe funkcje:
  - System zestawów (kit)
  - Typowe funkcję pod tryb z gildiami: 
    - **System depozytu** (schowek)
    - **System efektów** (zakup efektów za bloki emeraldów)
    - **Sklep** - Waluta serwerowa, system sprzedaży przedmiotów, zakup przedmiotów, rynek graczy, statystyki.
  - Więcej opcji konfiguracji
- Poprawki i optymalizacje.

### [v1.0.0] - Initial Release

- Pierwsze publiczne wydanie SGCore.
- Podstawowa struktura pluginu.
- System konfiguracji.
- System zarządzania komendami.

> Wpisy changeloga należy aktualizować zgodnie z faktyczną zawartością wydania.

## 🐛 Zgłaszanie błędów

Znalazłeś błąd lub masz pomysł na nową funkcję?

Utwórz zgłoszenie w [GitHub Issues](https://github.com/kub0vvik/SG-Core/issues).

W zgłoszeniu podaj:

1. Wersję Minecraft, np. `1.21.11`.
2. Wersję SGCore, np. `1.1`.
3. Opis problemu.
4. Kroki pozwalające odtworzyć błąd.
5. Logi serwera, jeśli są dostępne.

</details>

---

<a id="english"></a>
<details>
<summary><strong>🇬🇧 English</strong></summary>

## 📖 About the Project

**SGCore** is a modular core plugin designed for Minecraft servers.

Its goal is to provide essential administration tools, player management systems and utilities that make everyday server management easier.

The project focuses on modularity, clean code and configurable features that can be adapted to the needs of each server.

## ✨ Features

- **Administration System** – tools for managing the server and its players.
- **Teleportation System** – TPA requests, administrative teleportation and configurable teleport delays.
- **Homes System** – the number of homes a player can set depends on their permission:
  - `sgcore.homes.unlimited` – unlimited homes,
  - `sgcore.homes.<number>` – a specific number of homes.
- **HelpOP System** – player-to-staff support requests, with the option to send messages to a Discord webhook configured by the server owner. Staff notifications: `sgcore.helpop.notify`.
- **CombatLog Protection** – prevents players from escaping combat by disconnecting.
- **Vanish System** – allows staff members to hide from other players.
- **Chat Management** – global chat control and broadcast messages.
- **GUI System** – an inventory-based administration interface.
- **Cooldown Manager** – reusable command cooldown management.
- **ConfigManager** – configurable messages, settings and GUI elements.
- **SQLite** – persistent storage for supported systems.

## 📋 Commands

The following list reflects the commands and permissions documented for the project. Keep this table in sync with the actual plugin implementation.

### 🛡️ Administrative Commands

| Command | Description | Permission |
|:---|:---|:---|
| `/sgcore` | Opens the main plugin management menu | `sgcore.root` |
| `/fly` | Toggles flight mode | `sgcore.mod` |
| `/gm` | Changes the game mode | `sgcore.mod` |
| `/god` | Toggles god mode | `sgcore.mod` |
| `/bc` | Sends a broadcast message | `sgcore.admin.bc` |
| `/chat` | Manages global chat | `sgcore.mod` |
| `/vanish` | Toggles vanish mode | `sgcore.vanish` (`sgcore.vanish.see` allows seeing vanished players) |
| `/tp` | Teleports to a player | `sgcore.tp` |
| `/tphere` | Teleports a player to you | `sgcore.tphere` |
| `/tpall` | Teleports all players | `sgcore.tpall` |
| `/setspawn` | Sets the server spawn point | `sgcore.setspawn` |
| `/time` | Changes the server time | `sgcore.mod` |
| `/ping` | Displays network information about a player | `sgcore.ping` |
| `/invsee` | Opens a player's inventory | `sgcore.mod` |
| `/speed` | Changes walking or flying speed | `sgcore.mod` |

### 👤 Player Commands

| Command | Description | Permission |
|:---|:---|:---|
| `/feed` | Restores hunger | `sgcore.player.feed` |
| `/heal` | Restores health | `sgcore.player.heal` |
| `/tpa` | Sends a teleport request | `sgcore.tpa` |
| `/tpaccept` | Accepts a teleport request | `sgcore.tpaccept` |
| `/tpdeny` | Denies a teleport request | `sgcore.tpadeny` |
| `/toggletpa` | Manages incoming TPA requests | `sgcore.toggletpa` |
| `/spawn` | Teleports to spawn | `sgcore.spawn` |
| `/rtp` | Random teleportation | `sgcore.rtp` |
| `/anvil` | Opens an anvil | `sgcore.anvil` |
| `/wb` | Opens a crafting table | `sgcore.workbench` |
| `/ec` | Opens an ender chest | `sgcore.ec` |
| `/helpop` | Sends a message to the staff team | `sgcore.helpop` |
| `/ignore` | Ignores a player | `sgcore.ignore` |
| `/ignorelist` | Displays the list of ignored players | `sgcore.ignorelist` |
| `/msg` | Sends a private message to a player | `sgcore.msg` |
| `/reply` | Replies to the latest private message | `sgcore.reply` |
| `/sethome` | Saves your current location as a home | `sgcore.home.set` |
| `/homes` | Displays your saved homes | `sgcore.homes` |
| `/home` | Teleports you to a saved home | `sgcore.home` |
| `/delhome` | Deletes a saved home | `sgcore.home.delete` |
| `/help` | Displays command help | No permission assigned |

### ℹ️ Permission Information

- `sgcore.mod` is a shared permission for selected moderation commands.
- `sgcore.homes.unlimited` grants an unlimited number of homes.
- `sgcore.homes.<number>` sets a home limit, for example `sgcore.homes.3`.
- `sgcore.vanish.see` allows staff members to see players using vanish.

Command availability and required permissions may depend on the plugin version and server configuration.

## 📥 Installation

1. Download the latest version from [GitHub Releases](https://github.com/kub0vvik/SG-Core/releases).
2. Place the `.jar` file into your server's `plugins` directory.
3. Restart the server.
4. Configure the files generated in the `plugins/SGCore` directory.

## 🛠️ Requirements

- Minecraft 1.21.11
- Java 21
- Spigot / Paper

## 🔨 Building from Source

Clone the repository:

```bash
git clone https://github.com/kub0vvik/SG-Core.git
cd SG-Core
```

Build the plugin:

```bash
./gradlew clean shadowJar
```

**Windows:**

```bat
gradlew.bat clean shadowJar
```

The compiled JAR will be available in:

```text
build/libs/
```

## 📜 Changelog

Project version history.


### [Unreleased]

- Planned new features:
  - Kit system.
  - Guild Survival game mode features:
    - **Vault System** – personal storage system.
    - **Effects System** – purchase custom effects using emerald blocks.
    - **Shop System** – server currency, item selling and purchasing, player marketplace and statistics.
  - More configuration options.
- Bug fixes and optimizations.

### [v1.0.0] - Initial Release

- First public SGCore release.
- Initial plugin structure.
- Configuration system.
- Command management system.

> Keep the changelog up to date with the actual contents of each release.

## 🐛 Bug Reports & Suggestions

Found a bug or have an idea for a new feature?

Open an issue on [GitHub Issues](https://github.com/kub0vvik/SG-Core/issues).

Please include:

1. Minecraft version, e.g. `1.21.11`.
2. SGCore version, e.g. `1.1`.
3. A description of the problem.
4. Steps to reproduce the issue.
5. Server logs, if available.

</details>

---

<div align="center">
  <strong>SGCore</strong>
  <br>
  Made for Minecraft server communities.
  <br><br>
  <a href="https://github.com/kub0vvik/SG-Core">GitHub Repository</a> ·
  <a href="https://github.com/kub0vvik/SG-Core/releases">Releases</a> ·
  <a href="https://github.com/kub0vvik/SG-Core/issues">Issues</a>
</div>
