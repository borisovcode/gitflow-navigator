# Marketplace upload sheet

Everything needed to fill the **Upload plugin** form for **Gitflow Navigator 1.5.0**.

> The Marketplace token is **not** stored in this repository and must never be
> committed. Revoke and reissue it in your JetBrains Account after publishing.

## Release status

- **1.5.0 was uploaded via the Marketplace API on 2026-12-12** by the release
  workflow. The update is pending moderation; the public updates list still
  shows 1.4.3 until it is approved.
- The previous release, 1.4.0, was uploaded via the Marketplace API on 2026-12-05.
- Declared `since-build=253`; the Marketplace compatibility list resolves to
  **2025.3+** for IDEA, WebStorm, PyCharm and the other IntelliJ-based IDEs.
- Future `v*` tags are published automatically by the release workflow through
  the `PUBLISH_TOKEN` repository secret.

## Artifact

| Property | Value |
| --- | --- |
| File | `build/distributions/gitflow-navigator-1.5.0.zip` |
| Size | 279 007 bytes (273 KB) |
| SHA-256 | `318e8ce1957451dac0e83fb27d092c4f1f0989158abe43f7c05a3011e32e129d` |
| Plugin ID | `com.borisovcode.gitflow.navigator` |
| Version | `1.5.0` |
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

## What's new (release notes for 1.5.0)

```text
Release cockpit before Start Release: suggests the next semantic version from
the latest tag and the commits since it, shows the commits that will be included,
and generates Markdown release notes grouped by conventional commit type
(features, fixes, breaking changes and so on).
Optional version bump in package.json, composer.json, gradle.properties,
build.gradle, build.gradle.kts, pom.xml, Cargo.toml, pyproject.toml and
Chart.yaml on the new release branch.
Copy Release Notes from the dialog with one click.
```

## Screenshot URLs (public, return HTTP 200)

```text
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/01-menu.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/02-start-feature.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/03-options.png
```

## Automatic publishing

The release workflow uploads every `v*` tag to the Marketplace after building
the plugin. The token is stored as the `PUBLISH_TOKEN` repository secret:

```sh
gh secret set PUBLISH_TOKEN --repo borisovcode/gitflow-navigator
```

If the secret is missing, the release build fails before the GitHub release is
created. The workflow also refuses to publish when the `v*` tag does not match
the version in `build.gradle`, and it runs the test suite before building. For a one-off upload, use the **Upload update** form in the author
dashboard with the ZIP from `build/distributions/`.

## Pre-flight checklist

- [ ] Logged in to https://plugins.jetbrains.com with the JetBrains Account
- [ ] Email of the account is verified
- [ ] Vendor profile **BORISOVCODE** selected
- [ ] Developer Agreement accepted
- [ ] ZIP uploaded (273 KB, well under the 400 MB limit)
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
