# Compatibility

## Supported IDE lines

| Platform line | Build | Java | Status |
| --- | --- | --- | --- |
| 2026.2 | 262 | 25 | Supported since 1.0.0 |
| 2026.3 | 263 | 25 | Supported and verified (see CHANGELOG) |
| 2026.1 | 261 | 21 | Not supported by this build |
| 2025.3 | 253 | 21 | Not supported by this build |

`since-build=262`, no upper bound (`until-build` is not set).

## Why 2026.2+

The plugin is compiled against the IntelliJ Platform 2026.2 and targets Java 25
bytecode, the runtime 2026.2+ uses. Supporting 2025.3/2026.1 is not a one-line
`since-build` change:

- the plugin must be compiled with a matching Java level (`--release 21`);
- every API used by the plugin and by the `git4idea`/`tasks` integrations must be
  verified against the older platform with the IntelliJ Plugin Verifier;
- the finish, branch and task code paths must be tested on each line.

That backport is tracked separately. Until it is done, use the version of the
plugin that matches your IDE line, or stay on 2026.2+.

## Checking compatibility

The verifier targets are declared in `build.gradle` under
`intellijPlatform.pluginVerification.ides`. Run:

```sh
./gradlew verifyPlugin
```

The build also accepts a locally installed JetBrains Toolbox IDE: when
`~/.local/share/JetBrains/Toolbox/apps/webstorm` exists, the build uses it instead
of downloading `WebStorm-2026.2.3` from `download.jetbrains.com`. This is useful
where JetBrains downloads are unreachable without a proxy.

## Future IDE lines

`until-build` is unbounded. A new line is declared supported after:

1. a successful `./gradlew verifyPlugin` against it;
2. a release that updates this file, the README and the Marketplace description.
