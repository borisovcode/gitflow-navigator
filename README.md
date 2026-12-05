# Gitflow Navigator for JetBrains IDEs

[![CI](https://github.com/borisovcode/gitflow-navigator/actions/workflows/ci.yml/badge.svg)](https://github.com/borisovcode/gitflow-navigator/actions/workflows/ci.yml)
[![JetBrains Marketplace](https://img.shields.io/jetbrains/plugin/v/36165-gitflow-navigator.svg?label=marketplace)](https://plugins.jetbrains.com/plugin/36165-gitflow-navigator)
[![Downloads](https://img.shields.io/jetbrains/plugin/d/36165-gitflow-navigator.svg)](https://plugins.jetbrains.com/plugin/36165-gitflow-navigator)

A Git Flow UI for IntelliJ IDEA, WebStorm and PyCharm. It provides a UI layer for the
[git-flow](https://github.com/nvie/gitflow) CLI and covers the feature, release, hotfix
and bugfix branch types.

> **Gitflow Navigator** is a maintained fork of the abandoned
> [Git Flow Integration](https://github.com/OpherV/gitflow4idea) by Opher Vishnia.
> It is **not** affiliated with or endorsed by the original author.
> See [NOTICE](NOTICE) for the full attribution.

Works with both CLI implementations:

- [git-flow AVH](https://github.com/petervanderdoes/gitflow-avh) — legacy, unmaintained;
- [git-flow-next](https://github.com/gittower/git-flow-next) — modern Go implementation.

## Installation

- **JetBrains Marketplace:** [Gitflow Navigator](https://plugins.jetbrains.com/plugin/36165-gitflow-navigator).
- **From disk:** download the release ZIP and use
  *Settings → Plugins → ⚙ → Install Plugin from Disk…*
- **Custom plugin repository:**
  *Settings → Plugins → ⚙ → Manage Plugin Repositories…* →
  `https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/updatePlugins.xml`

A `git flow` CLI (`git-flow` or `git-flow-next`) must be available on `PATH`.

## Migrating from Git Flow Integration

If you used the original [Git Flow Integration](https://github.com/OpherV/gitflow4idea) plugin:

1. **Install Gitflow Navigator** from the Marketplace, from disk, or from the custom repository.
2. **Uninstall or disable the original plugin.** Running both is technically possible, but the menus and status bar entries are duplicated.
3. **Open the project.** An existing git-flow repository is detected automatically, including a repository initialised with git-flow AVH. No re-initialisation is required.
4. **Check the options once.** Settings live in `.idea/gitflowNavigator.xml`; on
   first launch they are migrated from the original plugin's workspace settings.
5. Use **Git → Gitflow Navigator** or the **Gitflow** status bar widget. The branch model and workflow are the same.
6. If the status bar says *"no gitflow"*, run `git flow init -f` in the project once.

Both **git-flow AVH** and **git-flow-next** are supported; the edition is detected from `git flow version`.

## Supported IDEs

- IntelliJ IDEA 2025.3, 2026.1, 2026.2 and 2026.3
- WebStorm 2025.3, 2026.1, 2026.2 and 2026.3
- PyCharm 2025.3, 2026.1, 2026.2 and 2026.3
- Any other IntelliJ Platform 2025.3+ IDE that bundles **Git4Idea** and the **Tasks** plugin.

`since-build=253`; no upper bound. The plugin is compiled for Java 21 and verified
with the IntelliJ Plugin Verifier against every listed line; see
[docs/COMPATIBILITY.md](docs/COMPATIBILITY.md).

## Screenshots

![Gitflow Navigator menu](docs/marketplace/screenshots/01-menu.png)

![New Feature dialog](docs/marketplace/screenshots/02-start-feature.png)

![Gitflow Navigator settings](docs/marketplace/screenshots/03-options.png)

## Getting started

For the best introduction to `git flow`, read Jeff Kreeftmeijer's blog post:
[http://jeffkreeftmeijer.com/2010/why-arent-you-using-git-flow/](http://jeffkreeftmeijer.com/2010/why-arent-you-using-git-flow/)

Or have a look at this cheat sheet by Daniel Kummer:
[http://danielkummer.github.io/git-flow-cheatsheet/](http://danielkummer.github.io/git-flow-cheatsheet/)

## Why a fork

The original Git Flow Integration has not been updated since 2021 and its pull requests
have not been merged for years, so it no longer works with current IntelliJ-based IDEs.
Gitflow Navigator keeps the familiar UI while modernising the build and adding support
for current IDE releases and for git-flow-next.

## Credits

- **Opher Vishnia** and all contributors — the original *Git Flow Integration*
  (Apache 2.0), on which this plugin is based.
- **Vincent Driessen** — the git-flow branching model.
- **Peter van der Does** and contributors — git-flow AVH.
- **The Tower team** — git-flow-next.
- **Kirill Likhodedov** — the original git4idea plugin.
- **JetBrains** — the IntelliJ Platform.

## Caveats

The plugin covers init/feature/release/hotfix/bugfix and relies on the installed
`git flow` CLI. Behaviour may differ slightly between git-flow AVH and git-flow-next.

## Contributing

Issues and pull requests are welcome at
[https://github.com/borisovcode/gitflow-navigator](https://github.com/borisovcode/gitflow-navigator).
Please read [CONTRIBUTING.md](CONTRIBUTING.md) first: this is an English-first
project and all code, comments, commits and documentation are written in English.

## More from BORISOVCODE

- [opencode-open-in](https://github.com/borisovcode/opencode-open-in) — OpenCode
  Desktop plugin that opens the project, files at their line, terminals and Git
  links in your editor. Remote-SSH and custom editors included.

## License

Apache License 2.0 — see [LICENSE.txt](LICENSE.txt) and [NOTICE](NOTICE).

Copyright 2013-2021 Opher Vishnia and contributors.
Copyright 2026 BORISOVCODE.
