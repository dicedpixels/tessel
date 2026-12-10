# Tessel

Shared library for dicedpixels' mods.

## ✨ Features

<table>
    <tr>
        <td><b>JSON configuration</b><br>
            <small>Backed by Gson. Config classes use plain fields; missing keys keep their defaults, unknown keys
                are logged, and invalid values fall back to defaults.</small></td>
    </tr>
    <tr>
        <td><b>Config building blocks</b><br>
            <small>Config lists, on/off/reset/done buttons and validated edit boxes for integers, floats and hex
                colors.</small></td>
    </tr>
    <tr>
        <td><b>Helpers</b><br>
            <small>Keybindings, command arguments and command feedback messages.</small></td>
    </tr>
</table>

## 🛠️ Development

### Usage

Add the releases repository to the consuming project:

```gradle
repositories {
    maven { url = 'https://maven.dicedpixels.xyz/releases/' }
}
```

Set `tessel_version` in `gradle.properties`, then declare Tessel with both `implementation` and `include`:

```gradle
dependencies {
    implementation "xyz.dicedpixels:tessel:${project.tessel_version}"
    include "xyz.dicedpixels:tessel:${project.tessel_version}"
}
```

`implementation` makes Tessel available to the compiler. `include` bundles it in the consuming mod's jar.

Tessel uses split environment source sets. When consuming it directly from another Gradle project, expose its full mod
jar through a custom outgoing configuration such as `modElements` and consume that configuration. Plain
`api project(...)` resolves a main-only jar and misses client classes.

### Maven Local

Publish a local build from the Tessel checkout:

```powershell
.\gradlew.bat publishToMavenLocal
```

Add `mavenLocal()` before the releases repository in the consuming project so the local build takes precedence:

```gradle
repositories {
    mavenLocal()
    maven { url = 'https://maven.dicedpixels.xyz/releases/' }
}
```

### Publishing

Set the `MAVEN_USER` and `MAVEN_PASSWORD` environment variables, then publish to the releases repository:

```powershell
.\gradlew.bat publish
```
