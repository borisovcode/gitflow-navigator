# Marketplace upload sheet

Everything needed to fill the **Upload plugin** form for **Gitflow Navigator 1.3.0**.

> The Marketplace token is **not** stored in this repository and must never be
> committed. Revoke and reissue it in your JetBrains Account after publishing.

## Artifact

| Property | Value |
| --- | --- |
| File | `build/distributions/gitflow-navigator-1.3.0.zip` |
| Size | 187 953 bytes (184 KB) |
| SHA-256 | `b74f86782735b92fcd5f6a93764459b661f714abcbb064cd95e1cdb75a1be613` |
| Plugin ID | `com.borisovcode.gitflow.navigator` |
| Version | `1.3.0` |
| `since-build` | `262` (2026.2) |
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

## What's new (release notes for 1.3.0)

```text
Branches submenu: see the existing feature/release/hotfix/bugfix branches and
switch to one with a click.
Finish preview: the plugin shows the branches it will merge, the tag it will
create and whether the source branch will be deleted.
Advanced -> Restore Finished Branch: re-creates a branch deleted by finish at
the commit it pointed to, without rewriting history.
```

## Screenshot URLs (public, return HTTP 200)

```text
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/01-menu.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/02-start-feature.png
https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/03-options.png
```

## Pre-flight checklist

- [ ] Logged in to https://plugins.jetbrains.com with the JetBrains Account
- [ ] Email of the account is verified
- [ ] Vendor profile **BORISOVCODE** selected
- [ ] Developer Agreement accepted
- [ ] ZIP uploaded (184 KB, well under the 400 MB limit)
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
