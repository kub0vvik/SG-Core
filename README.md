SGCore

<p align="center">
  <strong>A modular Minecraft server core plugin.</strong>
  <br>
  Powerful tools, administration features and utilities in one plugin.
</p>
<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.21.11-green?style=for-the-badge&logo=minecraft&logoColor=white">
  <img src="https://img.shields.io/badge/Java-21-orange?style=for-the-badge&logo=openjdk&logoColor=white">
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white">
  <img src="https://img.shields.io/badge/Platform-Spigot%20%2F%20Paper-blue?style=for-the-badge">
</p>
<p align="center">
  <a href="#polski">🇵🇱 Polski</a> ·
  <a href="#english">🇬🇧 English</a>
</p>

⸻

<details open>
<summary><strong>🇵🇱 Polski</strong></summary>

O projekcie

SGCore to modularny plugin typu Core przeznaczony dla serwerów Minecraft.

Jego celem jest dostarczenie najważniejszych narzędzi administracyjnych, systemów zarządzania graczami oraz funkcji ułatwiających codzienne zarządzanie serwerem.

Projekt stawia na modularność, przejrzysty kod i możliwość dostosowania poszczególnych funkcji do potrzeb serwera.

✨ Funkcje

* System administracyjny – narzędzia do zarządzania serwerem i graczami.
* Teleportacja – TPA, teleportacja administracyjna i opóźnienia teleportacji.
* CombatLog – ochrona przed ucieczką z walki poprzez wylogowanie.
* Vanish – ukrywanie administracji przed innymi graczami.
* Zarządzanie czatem – kontrola globalnego czatu i wiadomości broadcast.
* GUI – interfejs administracyjny oparty na ekwipunku.
* Cooldown Manager – zarządzanie czasem odnowienia komend.
* ConfigManager – konfigurowalne wiadomości, ustawienia i elementy GUI.
* SQLite – trwałe przechowywanie danych obsługiwanych systemów.

📋 Komendy

Permisje w poniższych tabelach są propozycją konwencji nazewnictwa. Należy je dopasować do rzeczywistych wpisów w plugin.yml.

🛡️ Komendy administracyjne

Komenda	Opis	Permisja
/sgcore	Główne menu administracyjne	sgcore.admin
/fly	Włącza/wyłącza latanie	sgcore.command.fly
/gm	Zmienia tryb gry	sgcore.command.gm
/god	Włącza/wyłącza nieśmiertelność	sgcore.command.god
/feed	Przywraca głód	sgcore.command.feed
/heal	Przywraca zdrowie	sgcore.command.heal
/bc	Wysyła wiadomość broadcast	sgcore.admin.bc
/chat	Zarządza globalnym czatem	sgcore.command.chat
/vanish	Włącza/wyłącza vanish	sgcore.command.vanish
/tp	Teleportuje do gracza	sgcore.command.tp
/tpall	Teleportuje wszystkich graczy	sgcore.command.tpall
/tphere	Przywołuje gracza do siebie	sgcore.command.tphere
/setspawn	Ustawia punkt odradzania	sgcore.command.setspawn

👤 Komendy dla graczy

Komenda	Opis	Permisja
/tpa	Wysyła prośbę o teleportację	sgcore.command.tpa
/tpaccept	Akceptuje prośbę o teleportację	sgcore.command.tpaccept
/tpdeny	Odrzuca prośbę o teleportację	sgcore.command.tpdeny
/toggletpa	Zarządza otrzymywaniem próśb TPA	sgcore.command.toggletpa
/spawn	Teleportuje na spawn	sgcore.command.spawn
/rtp	Losowa teleportacja	sgcore.command.rtp

Dostępność komend i wymagane permisje zależą od aktualnej wersji pluginu oraz konfiguracji.

📥 Instalacja

1. Pobierz najnowszą wersję z GitHub Releases.
2. Umieść plik .jar w folderze plugins serwera.
3. Uruchom ponownie serwer.
4. Skonfiguruj pliki wygenerowane w folderze plugins/SGCore.

🛠️ Wymagania

* Minecraft 1.21.11
* Java 21
* Spigot / Paper

🔨 Budowanie projektu

Sklonuj repozytorium:

git clone https://github.com/kub0vvik/SG-Core.git
cd SG-Core

Zbuduj plugin:

./gradlew clean shadowJar

Windows:

gradlew.bat clean shadowJar

Gotowy plik JAR znajdziesz w:

build/libs/

📜 Changelog

Historia zmian projektu.

[Unreleased]

* Planowane nowe funkcje.
* Poprawki i optymalizacje.

[v1.0.0] - Initial Release

* Pierwsze publiczne wydanie SGCore.
* Podstawowa struktura pluginu.
* System konfiguracji.
* System zarządzania komendami.

Wpisy changeloga należy aktualizować zgodnie z faktyczną zawartością wydania.

🐛 Zgłaszanie błędów

Znalazłeś błąd lub masz pomysł na nową funkcję?

Utwórz zgłoszenie w GitHub Issues.

W zgłoszeniu podaj:

* Wersję Minecraft.
* Wersję SGCore.
* Opis problemu.
* Kroki pozwalające odtworzyć błąd.
* Logi serwera, jeśli są dostępne.

</details>

⸻

<details>
<summary><strong>🇬🇧 English</strong></summary>

About

SGCore is a modular Minecraft server core plugin.

It aims to provide essential administration tools, player management systems and utilities that simplify everyday server management.

The project focuses on modularity, clean code and configurable features.

✨ Features

* Administration System – tools for managing servers and players.
* Teleportation System – TPA, administrative teleportation and teleport delays.
* CombatLog Protection – prevents players from escaping combat by disconnecting.
* Vanish System – hide staff members from other players.
* Chat Management – global chat control and broadcast messages.
* GUI System – inventory-based administration interface.
* Cooldown Manager – reusable command cooldown management.
* ConfigManager – configurable messages, settings and GUI elements.
* SQLite – persistent data storage for supported systems.

📋 Commands

The permissions listed below are proposed naming conventions. They should be adjusted to match the actual permissions registered in plugin.yml.

🛡️ Administrative Commands

Command	Description	Permission
/sgcore	Main administration menu	sgcore.admin
/fly	Toggle flight mode	sgcore.command.fly
/gm	Change game mode	sgcore.command.gm
/god	Toggle god mode	sgcore.command.god
/feed	Restore hunger	sgcore.command.feed
/heal	Restore health	sgcore.command.heal
/bc	Send a broadcast message	sgcore.admin.bc
/chat	Manage global chat	sgcore.command.chat
/vanish	Toggle vanish mode	sgcore.command.vanish
/tp	Teleport to a player	sgcore.command.tp
/tpall	Teleport all players	sgcore.command.tpall
/tphere	Teleport a player to you	sgcore.command.tphere
/setspawn	Set the server spawn	sgcore.command.setspawn

👤 Player Commands

Command	Description	Permission
/tpa	Send a teleport request	sgcore.command.tpa
/tpaccept	Accept a teleport request	sgcore.command.tpaccept
/tpdeny	Deny a teleport request	sgcore.command.tpdeny
/toggletpa	Toggle incoming TPA requests	sgcore.command.toggletpa
/spawn	Teleport to spawn	sgcore.command.spawn
/rtp	Random teleportation	sgcore.command.rtp

Command availability and permissions depend on the plugin version and configuration.

📥 Installation

1. Download the latest version from GitHub Releases.
2. Place the .jar file into your server’s plugins directory.
3. Restart your server.
4. Configure the files generated in plugins/SGCore.

🛠️ Requirements

* Minecraft 1.21.11
* Java 21
* Spigot / Paper

🔨 Building from Source

Clone the repository:

git clone https://github.com/kub0vvik/SG-Core.git
cd SG-Core

Build the plugin:

./gradlew clean shadowJar

Windows:

gradlew.bat clean shadowJar

The compiled JAR will be available in:

build/libs/

📜 Changelog

Project version history.

[Unreleased]

* Planned new features.
* Bug fixes and optimizations.

[v1.0.0] - Initial Release

* First public SGCore release.
* Initial plugin structure.
* Configuration system.
* Command management system.

Update the changelog to reflect the actual contents of each release.

🐛 Bug Reports & Suggestions

Found a bug or have an idea for a new feature?

Open an issue on GitHub Issues.

Please include:

* Minecraft version.
* SGCore version.
* Problem description.
* Steps to reproduce the issue.
* Server logs, if available.

</details>

⸻

<p align="center">
  <strong>SGCore</strong>
  <br>
  Made for Minecraft server communities.
  <br><br>
  <a href="https://github.com/kub0vvik/SG-Core">GitHub Repository</a> ·
  <a href="https://github.com/kub0vvik/SG-Core/releases">Releases</a> ·
  <a href="https://github.com/kub0vvik/SG-Core/issues">Issues</a>
</p>