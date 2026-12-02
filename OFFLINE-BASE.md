# Rhenium Loader — base build

Offline Java 21 installer for the supplied Rhenium Client 1.0.2 (Minecraft 1.21.11, Fabric Loader >= 0.19.3, Fabric API required). This is not a three-client merge and does not install Fabric or Fabric API. Only the original base mod is supported; its SHA-256 is pinned in the installer. No network calls, telemetry, automatic downloads, or deletion of other mods are performed by the installer itself. The base mod is separate and has not been runtime-tested here.

## Build

With JDK 21, run from this directory:

```sh
mkdir -p build/payload
javac --release 21 -d build RheniumLoader.java
# Supply your own original rhenium-client-1.0.2.jar:
cp rhenium-client-1.0.2.jar build/payload/
jar --create --file Rhenium-Loader.jar --main-class RheniumLoader -C build .
java -jar Rhenium-Loader.jar
```

Alternatively compile without the payload and place the original JAR in the working directory when running the loader. On Windows, use PowerShell equivalents of mkdir/cp.

The GUI asks for the existing Minecraft instance or mods directory and installed Fabric Loader version. The version and Fabric API availability are user-confirmed rather than automatically detected. Close Minecraft before installing. CLI for local testing: `java -jar Rhenium-Loader.jar --install <instance> 0.19.3`.

## Validation

Compiled on OpenJDK 21; CLI install, idempotent install, duplicate mod rejection and minimum loader rejection tested. In-game behavior and graphical interaction not tested. No third-party decompiled source is included in this repository.
