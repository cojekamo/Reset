# Rhenium Loader

Double-click `Rhenium-Loader.jar` with Java 21, or run `java -jar Rhenium-Loader.jar`. Close Minecraft and the launcher first. The installer contains one Rhenium mod for Minecraft 1.21.11.

- **Prism / MultiMC** — Browse to the Fabric instance, its game directory, or its mods folder. Setup reads the installed loader version and can update the existing Fabric component.
- **Minecraft Launcher** — Select Minecraft Launcher and browse to its main game directory. Setup can install the chosen Fabric version profile. Pick that version when creating or editing a launcher installation with the same game directory.
- **ATLauncher or a custom game directory** — Configure Minecraft 1.21.11 and the chosen Fabric Loader in your launcher first. Select Existing Fabric instance and browse to the instance game directory or its mods folder.

Use **Refresh versions** to list compatible stable versions from Fabric, or type the desired version. If Fabric API is missing, setup downloads a matching release from Modrinth and checks its SHA-512. Replaced Rhenium JARs and modified Prism metadata are backed up in the instance’s `rhenium-backups` folder. Running setup again detects an identical installation.

## Build the executable

From the repository root with a JDK 21, supply a compatible Rhenium client JAR:

```sh
java Build.java /path/to/rhenium-client.jar
java -jar Rhenium-Loader.jar --info
```

The build only uses JDK tools. It embeds the input file as the payload of the executable beside `Build.java`. The client binary is distributed separately from this source repository.
