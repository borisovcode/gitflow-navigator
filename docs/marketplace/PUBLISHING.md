# Marketplace upload sheet

Everything needed to fill the **Upload plugin** form for **Gitflow Navigator 1.4.0**.

> The Marketplace token is **not** stored in this repository and must never be
> committed. Revoke and reissue it in your JetBrains Account after publishing.

## Release status

- **1.4.0 uploaded via the Marketplace API on 2026-12-05.**
- Update ID `1232476`; the API returns `approve=false`, `listed=false` until
  moderation completes.
- Declared `since-build=253`; the Marketplace compatibility list resolves to
  **2025.3+** for IDEA, WebStorm, PyCharm and the other IntelliJ-based IDEs.
- Future `v*` tags are published automatically by the release workflow through
  the `PUBLISH_TOKEN` repository secret.

## Artifact

| Property | Value |
| --- | --- |
| File | `build/distributions/gitflow-navigator-1.4.0.zip` |
| Size | 186 479 bytes (182 KB) |
| SHA-256 | `6c126522e26a631b861bf100116ae048f584dc372bf22ae842e4252e12414d82` |
| Plugin ID | `com.borisovcode.gitflow.navigator` |
| Version | `1.4.0` |
| `since-build` | `253` (2025.3) |
| `until-build` | none (no upper bound) |
| Depends on | `com.intellij.modules.vcs`, `com.intellij.tasks`, `Git4Idea` |

## Form fields

| Field | Value |
| --- | --- |
| Name | `Gitflow Navigator` |
| Plugin ID | `com.borisovcode.gitflow.navigator` |
| Vendor | `BORISOVCODE` |
| Vendor URL | `https://github.com/borisovcode` |
| Plugin for | **IntelliJ-based IDEs** |
| Category | **Version Control** |
| Tags | `git`, `git-flow`, `gitflow`, `branching`, `workflow`, `vcs` |
| License | **Apache 2.0** (open source) |
| Source code URL | `https://github.com/borisovcode/gitflow-navigator` |
| Issue tracker | `https://github.com/borisovcode/gitflow-navigator/issues` |
| Pricing | **Free** |
| Release channel | **Stable** (do not mark as EAP) |
| Hidden | off |
| Ads | off |
| Vendor status | **Non-trader** (personal open-source project) |
| Icon | `docs/marketplace/icon-512.png` |
| Screenshots | `docs/marketplace/screenshots/01-menu.png`, `02-start-feature.png`, `03-options.png` |
| Description | [`DESCRIPTION.md`](DESCRIPTION.md) |

## What's new (release notes for 1.4.0)

```text
IntelliJ Platform 2025.3 and 2026.1 support: the plugin is compiled for Java 21
and now declares since-build=253, so the same build runs on 2025.3, 2026.1,
2026.2 and 2026.3.
Verified with the IntelliJ Plugin Verifier against WebStorm 2025.3 / 2026.1 /
2026.3 and PyCharm 2026.2 / 2026.3.
Migration guide from the original Git Flow Integration plugin.
```

## Screenshot URLs (public, return HTTP 200)

```text
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/01-menu.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/02-start-feature.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/03-options.png
```

## Publishing from the command line

```sh
./gradlew buildPlugin
scripts/publish-marketplace.sh
```

The script reads `PUBLISH_TOKEN` from the environment or from `.env`, takes the
version from `build.gradle` and uploads
`build/distributions/gitflow-navigator-<version>.zip`. Pass `--dry-run` to
validate the file and token without uploading, or pass an explicit ZIP path.

Copy `.env.example` to `.env` on a new machine. `.env` is git-ignored.

## Automatic publishing

The release workflow uploads every `v*` tag to the Marketplace after building
the plugin. The token is stored as the `PUBLISH_TOKEN` repository secret:

```sh
gh secret set PUBLISH_TOKEN --repo borisovcode/gitflow-navigator
```

If the secret is missing, the release build fails before the GitHub release is
created.

## Pre-flight checklist

- [ ] Logged in to https://plugins.jetbrains.com with the JetBrains Account
- [ ] Email of the account is verified
- [ ] Vendor profile **BORISOVCODE** selected
- [ ] Developer Agreement accepted
- [ ] ZIP uploaded (182 KB, well under the 400 MB limit)
- [ ] Description pasted from [`DESCRIPTION.md`](DESCRIPTION.md)
- [ ] Tags and category set
- [ ] License **Apache 2.0** + source code URL filled
- [ ] Icon and three screenshots attached
- [ ] Hidden off, channel **Stable**, ads off
- [ ] Trader status declared as **Non-trader**
- [ ] Submitted for moderation (usually 1–2 business days)

## After approval

- Listing: `https://plugins.jetbrains.com/plugin/<number>/gitflow-navigator`
- Users install it from **Settings → Plugins → Marketplace**; the custom
  repository (`docs/updatePlugins.xml`) is only needed for users who prefer it.
- Updates: same **Upload plugin** form → pick the existing plugin → upload the new ZIP.
