**Gitflow Navigator** — a clean Git Flow UI for JetBrains IDEs. Start, finish,
publish and track feature, release, hotfix and bugfix branches right from the IDE,
on top of the `git flow` CLI you already use.

It is a maintained fork of the abandoned [Git Flow Integration](https://github.com/OpherV/gitflow4idea)
plugin: the familiar workflow, ported to current IntelliJ Platform releases and
extended to support both major git-flow CLI implementations.

![Gitflow Navigator menu](https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/01-menu.png)

## Features

- **All four branch types** — feature, release, hotfix and bugfix: start, finish,
  publish and track, from *Git → Gitflow Navigator* or the status bar widget.
- **Branch list** — the *Branches* submenu shows the git-flow branches that already
  exist and switches to one with a single click.
- **Status bar widget** shows whether the current repository is git-flow enabled
  and gives one-click access to every operation.
- **Finish preview** — before a finish the plugin states exactly what will happen:
  which branches will be merged, which tag will be created and whether the source
  branch will be deleted.
- **Release cockpit** — before starting a release the plugin suggests the next
  semantic version from the latest tag and the commits since it, shows those
  commits, generates Markdown release notes grouped by conventional commit type,
  and can bump the version in `package.json`, `composer.json`, Gradle,
  `gradle.properties`, Maven, `Cargo.toml`, `pyproject.toml` and `Chart.yaml` on
  the new release branch.
- **Restore a finished branch** — *Advanced → Restore Finished Branch* re-creates a
  branch deleted by a previous finish at the commit it pointed to. History is never
  rewritten.
- **Safety checks** — an operation is refused, with an explanation, while a merge,
  rebase or revert is in progress, on a detached HEAD, when publishing without a
  remote, or when finishing with uncommitted changes.
- **One operation at a time** — a second git-flow command on the same repository is
  rejected instead of running concurrently.
- **Readable errors** — CLI output is translated into actionable messages (missing
  CLI, uninitialised repository, unsupported version, merge conflicts, dirty tree,
  existing branch, missing remote, authentication failures).
- **Options per branch type** — fetch from origin on start, push on finish, keep
  local/remote branches, keep the branch after finishing, no-ff merges, custom tag
  messages, "don't tag" releases and hotfixes. Options are stored in
  `.idea/gitflowNavigator.xml`, so a team shares them through the repository.
- **Task integration** — start and finish a git-flow branch together with an IDE task.
- **Two CLI implementations supported:**
  - [git-flow AVH](https://github.com/petervanderdoes/gitflow-avh) (the classic one);
  - [git-flow-next](https://github.com/gittower/git-flow-next) (the modern Go implementation).
- **Automatic detection** — the plugin reads the CLI edition from `git flow version`
  and understands both the AVH configuration keys and the git-flow-next
  `gitflow.branch.*` model, so existing repositories work without re-initialisation.
- **Correct per-CLI flags** — the options dialog shows the canonical `--fetch` and
  `--push` flags and translates them to `-F` / `-p` where a CLI requires it.
- **Non-interactive initialisation** — "Initialize Gitflow Repository" passes the
  branch names as flags, so it works with both CLIs in the IDE console.

## Supported IDEs

- IntelliJ IDEA 2025.3, 2026.1, 2026.2 and 2026.3
- WebStorm 2025.3, 2026.1, 2026.2 and 2026.3
- PyCharm 2025.3, 2026.1, 2026.2 and 2026.3
- Any other IntelliJ Platform 2025.3+ IDE that bundles **Git4Idea** and the
  **Tasks** plugin.

`since-build=253`; no upper build bound. The plugin is compiled for Java 21 and
verified with the IntelliJ Plugin Verifier against every listed line. The
compatibility matrix is in
[`docs/COMPATIBILITY.md`](https://github.com/borisovcode/gitflow-navigator/blob/main/docs/COMPATIBILITY.md).

## Requirements

- IntelliJ Platform **2025.3** or newer.
- A `git flow` command available on `PATH`:
  - **git-flow AVH** 1.12.x, or
  - **git-flow-next** 2.x.
- Built-in **Git4Idea** and **Tasks** plugins (enabled by default in JetBrains IDEs).

## Getting started

1. Open a Git repository in your IDE.
2. If git-flow is not initialised yet, choose **Git → Gitflow Navigator → Initialize
   Gitflow Repository…** and confirm the `master` / `develop` branch names.
3. Use the **Gitflow Navigator** menu or the **Gitflow** status bar widget to start
   and finish features, releases, hotfixes and bugfixes.

![New Feature dialog](https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/02-start-feature.png)

![Gitflow Navigator settings](https://raw.githubusercontent.com/borisovcode/gitflow-navigator/main/docs/marketplace/screenshots/03-options.png)

## Why a fork?

The original *Git Flow Integration* plugin has not shipped a release for more than
five years — the last one, 0.7.7, dates back to August 2021 — and it no longer runs
on recent IntelliJ Platform releases. Compatibility fixes offered upstream,
including a port to the 2026.2/2026.3 platform, have not been merged. Gitflow
Navigator keeps the UI developers already know, fixes those incompatibilities, and
adds support for git-flow-next — so you do not have to give up the Git Flow
workflow when you upgrade your IDE.

> If the original *Git Flow Integration* plugin is installed, uninstall it to avoid
> duplicate menu entries.

## Migrating from Git Flow Integration

1. Install **Gitflow Navigator** from the Marketplace (or from disk).
2. Uninstall or disable the original **Git Flow Integration** plugin to avoid
   duplicate menus and status bar entries.
3. Open the project: an existing git-flow repository is detected automatically,
   including one initialised with git-flow AVH. No re-initialisation is needed.
4. Check the options once: settings live in `.idea/gitflowNavigator.xml` and are
   migrated from the original plugin's workspace settings on first launch.
5. Use **Git → Gitflow Navigator** or the **Gitflow** status bar widget.

If the status bar says *"no gitflow"*, run `git flow init -f` once in the project.

## More from BORISOVCODE

- [opencode-open-in](https://github.com/borisovcode/opencode-open-in) — OpenCode
  Desktop plugin that opens the project, files at their line, terminals and Git
  links in your editor. Remote-SSH and custom editors included.

## Credits

- **Opher Vishnia** and contributors — the original *Git Flow Integration*
  (Apache License 2.0), on which this plugin is based.
- **Vincent Driessen** — the Git Flow branching model.
- **Peter van der Does** and contributors — git-flow AVH.
- **The Tower team** — git-flow-next.
- **JetBrains** — the IntelliJ Platform.

Gitflow Navigator is an independent project. It is not affiliated with or endorsed
by the original author, by JetBrains, or by the git-flow-next maintainers.

## License

Apache License 2.0. Source code: https://github.com/borisovcode/gitflow-navigator
