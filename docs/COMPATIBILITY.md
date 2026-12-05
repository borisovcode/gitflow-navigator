# Compatibility

## Supported IDE lines

| Platform line | Build | Status |
| --- | --- | --- |
| 2025.3 | 253 | Supported and verified |
| 2026.1 | 261 | Supported and verified |
| 2026.2 | 262 | Supported and verified |
| 2026.3 | 263 | Supported and verified |
| Future lines | 263+ | `until-build` is unbounded; verified per release |

`since-build=253`, no upper bound (`until-build` is not set). Any IntelliJ-based
IDE on build 253 or newer that bundles **Git4Idea** and the **Tasks** plugin can
run the plugin.

The IntelliJ Plugin Verifier reports the plugin as **Compatible** against:

- WebStorm 2025.3 (`WS-253.28294.332`)
- WebStorm 2026.1 (`WS-261.22158.274`)
- WebStorm 2026.2 (`WS-262.*`, the build platform)
- WebStorm 2026.3 (`WS-263.7307.348`, local Toolbox install)
- PyCharm 2026.2 (`PY-262.10968.92`)
- PyCharm 2026.3 (`PY-263.7307.351`)

## Java 21 bytecode

The 2026.x platform requires a JDK 25 toolchain to compile against it, but the
produced bytecode targets **Java 21** (`options.release = 21`). That is what
makes the same build run on 2025.3 and 2026.1, whose runtimes are Java 21, as
well as on 2026.2+ with Java 25.

Changing `since-build` alone would not be enough: the bytecode has to stay at
Java 21, and every used API has to exist on the oldest supported line. Both are
checked by the verifier targets below.

## Checking compatibility

The verifier targets are declared in `build.gradle` under
`intellijPlatform.pluginVerification.ides`. Run:

```sh
./gradlew verifyPlugin
```

The plugin is built against WebStorm 2026.2.3. When `download.jetbrains.com` is
unreachable (for example because of regional restrictions), pass `-PlocalIde` to
build against the WebStorm installed by JetBrains Toolbox instead:

```sh
./gradlew buildPlugin -PlocalIde
```

The verifier still downloads the 2025.3/2026.1 targets it needs. If those
downloads require a proxy, export the standard Java SOCKS properties first:

```sh
export JAVA_TOOL_OPTIONS="-DsocksProxyHost=10.68.68.14 -DsocksProxyPort=1080 -DsocksProxyVersion=5"
```

## Future IDE lines

`until-build` is unbounded. A new line is declared supported after:

1. a successful `./gradlew verifyPlugin` against it;
2. a release that updates this file, the README and the Marketplace description.
