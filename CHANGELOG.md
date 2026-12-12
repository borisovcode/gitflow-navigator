# Changelog

All notable changes to Gitflow Navigator are documented in this file.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and this project adheres to [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [1.5.0] - 2026-12-11

### Added
- **Release cockpit** before **Start Release**:
  - suggests the next semantic version from the latest tag and the commits since it;
  - shows the commits that will be included in the release;
  - generates a Markdown release-notes section grouped by conventional
    commit type (features, fixes, breaking changes and so on);
  - can bump the version in `package.json`, `composer.json`,
    `gradle.properties`, `build.gradle`, `build.gradle.kts`, `pom.xml`,
    `Cargo.toml`, `pyproject.toml` and `Chart.yaml` on the new release branch.
- The generated release notes can be copied from the dialog with one click.

## [1.4.3] - 2026-12-11

### Added
- Branch quick actions: **Publish**, **Rename...**, **Change Upstream...**,
  **Copy Branch Name**, **Copy Checkout Command**, **Show Commits...** and
  **Compare with...**.
- Branch rows can now show `ahead/behind` counters and a `merged` marker.
- **Rename** can optionally rename the branch on origin as well.
- **Compare with...** opens the standard Git branch comparison UI.

## [1.4.2] - 2026-12-11

### Added
- Each Feature, Release, Hotfix and Bugfix section now has its own
  **Branches...** submenu showing the last commit date next to every branch.
- Opening a branch now provides quick actions: **Checkout**, **Track &lt;type&gt;**
  (set the upstream remote branch) and **Delete...**. Delete asks whether the
  remote branch on origin should be removed as well.

### Changed
- Branches are sorted by last update date, newest first, instead of by name.

## [1.4.1] - 2026-12-10

### Fixed
- EDT deadlock when the git-flow status bar widget refreshed while a Python
  virtualenv was configured for Git hooks: the git-flow configuration is now
  loaded on a background thread from a single `git config --get-regexp` call per
  repository, and the widget only renders the last immutable snapshot. No
  `Future.get()`, sleeps or synchronous VFS refreshes run on the EDT anymore.

## [1.4.0] - 2026-12-05

### Added
- Support for IntelliJ Platform **2025.3** and **2026.1**: the plugin is now
  compiled for Java 21 bytecode and declares `since-build=253`, so the same build
  runs on 2025.3, 2026.1, 2026.2 and 2026.3.
- A migration guide from the original *Git Flow Integration* plugin in the
  README, the Marketplace description and `docs/MARKETPLACE.md`.
- `docs/COMPATIBILITY.md` with the supported IDE lines and verifier targets.
- `docs/PROMOTION.md` with launch copy and channel notes.
- A CI workflow that builds the plugin on every push and pull request.

### Changed
- Verification now covers WebStorm 2025.3 / 2026.1 / 2026.3 and PyCharm
  2026.2 / 2026.3; the IntelliJ Plugin Verifier reports the plugin as
  **Compatible** against all of them.
- The local Toolbox IDE fallback is opt-in (`-PlocalIde`) instead of replacing
  the pinned platform automatically, so CI and release builds always use
  WebStorm 2026.2.3.

## [1.3.0] - 2026-12-03

### Added
- A **Branches** submenu in the Gitflow Navigator menu (and in the status bar
  widget popup) that lists the existing feature, release, hotfix and bugfix
  branches. Selecting a branch checks it out.
- A confirmation preview before every **finish**: it names the target branches,
  the tag that will be created and whether the source branch will be deleted.
- **Advanced → Restore Finished Branch**: re-creates a branch deleted by a
  previous finish at the commit it pointed to. History is never rewritten. The
  last ten finishes are remembered in `.idea/gitflowNavigatorHistory.xml`.
- Unit tests for the preview text and the finish history (43 tests in total).

## [1.2.1] - 2026-12-03

### Fixed
- The custom plugin repository URL could not be read by the IDE: GitHub serves
  release assets with `Content-Disposition: attachment`, so the index is now
  published from `docs/updatePlugins.xml` on `main`. The release workflow keeps
  that file in sync with every tag.

## [1.2.0] - 2026-12-03

### Added
- Preflight checks before every operation. The plugin now refuses to run and
  explains what to fix when:
  - a merge, rebase, revert or cherry-pick is still in progress;
  - `HEAD` is detached instead of being on a branch;
  - a publish or track is started in a repository without remotes;
  - a finish is started with uncommitted changes (it merges, tags and deletes
    branches, so the working tree must be clean).
- A per-repository operation lock: a second git-flow operation on the same
  repository is rejected with a clear message instead of running concurrently.
- Actionable failure messages: CLI output is parsed into human text for a
  missing CLI, an uninitialised repository, an unsupported `git flow` version,
  merge conflicts, a dirty working tree, an existing branch, a missing remote
  and authentication failures.
- 12 new unit tests (35 in total) covering the error parser and the lock.

### Changed
- The generic "Please have a look at the Version Control console for more
  details" notification is gone; every failure now names the actual problem.

## [1.1.0] - 2026-12-03

### Added
- New unit tests for the legacy settings migration (5 tests, 23 in total).

### Changed
- Plugin options are stored per project in `.idea/gitflowNavigator.xml` instead of
  `workspace.xml`: the configuration is now shared through the repository and
  survives project re-import. Values from older versions are migrated
  automatically the first time a project is opened.
- The `git flow` command is created once and cached in `GitFlowCommand` instead
  of being re-created through reflection on every operation. If a future IDE
  build stops exposing the command, the plugin reports a readable error instead
  of failing with a `NullPointerException` and a stack trace.

### Fixed
- Custom tag and hotfix messages looked reset after reopening the settings
  dialog: values were written under `<option>_text` but read from
  `<option>text`. Both the settings page and the command builder now use the
  same accessors.
- The **Apply** button stayed enabled after saving because of the same key
  mismatch.

## [1.0.5] - 2026-11-15

### Changed
- Vendor name is written **BORISOVCODE** everywhere (plugin descriptor, build
  scripts, release workflow, documentation).

## [1.0.4] - 2026-11-15

### Changed
- Final plugin icon: two branches (blue on top, teal at the bottom) merge into a
  single node, with a `< = >` code tag in the centre, on a navy tile.
- Dark-theme icon uses lifted accents (`pluginIcon_dark.svg`).
- Marketplace icons regenerated (512/128 px, dark 512 px) and the scale-check
  sheet updated; icon sources renamed to `docs/marketplace/icon/merge-flow*.svg`.

## [1.0.3] - 2026-11-15

### Changed
- New plugin icon: a route with two waypoints that ends in a forward arrow,
  on a light tile; the waypoint ring and the arrow head stay legible at 16 px.
- Matching dark-theme icon (`pluginIcon_dark.svg`).
- Marketplace icon regenerated at 512 and 128 px; added a dark 512 px preview.

## [1.0.2] - 2026-11-15

### Added
- Plugin icon (`META-INF/pluginIcon.svg` and `pluginIcon_dark.svg`).
- Marketplace assets: 512/128 px icon, three UI screenshots and a long listing
  description (`docs/marketplace/`, `docs/MARKETPLACE.md`).
- `CHANGELOG.md`.

## [1.0.1] - 2026-11-15

### Added
- Unit tests for CLI edition detection, git-flow-next configuration parsing and
  flag mapping (18 tests).

### Changed
- The options dialog now displays the canonical `--fetch` and `--push` flags;
  they are translated per CLI (git-flow AVH uses `-F`/`-p` where required).
- The status bar widget refreshes itself after the git-flow version check.

## [1.0.0] - 2026-11-14

### Added
- First release of **Gitflow Navigator**, a maintained fork of the abandoned
  *Git Flow Integration* plugin.
- Support for IntelliJ Platform **2026.2** and **2026.3**.
- Support for both **git-flow AVH** and **git-flow-next**:
  - CLI edition detection from `git flow version`;
  - reading of the AVH configuration keys and the git-flow-next
    `gitflow.branch.*` model;
  - per-CLI flag mapping;
  - non-interactive custom initialization for git-flow-next.
- Feature, release, hotfix and bugfix operations (start, finish, publish,
  track), status bar widget, task integration and Gitflow options.
- GitHub Actions workflow that builds and publishes a release (ZIP +
  `updatePlugins.xml`) when a `v*` tag is pushed.

### Changed
- New plugin identity: ID `com.borisovcode.gitflow.navigator`, vendor
  **BORISOVCODE**, action/menu/widget/notification/state identifiers renamed to
  avoid clashing with the original plugin.
- Build migrated to the IntelliJ Platform Gradle Plugin 2.x, Gradle 9.8.1 and a
  Java 25 toolchain.
- All deprecated API usages removed; code ported to the 2026.x platform APIs.

### Fixed
- `Do not call synchronous repository update in EDT` when the Gitflow menu was
  built on a background thread in 2026.3.
- `Access is allowed from Event Dispatch Thread (EDT) only` when resolving the
  current repository from the status bar widget.

### Credits
- Based on *Git Flow Integration* by Opher Vishnia and contributors
  (Apache License 2.0). See [NOTICE](NOTICE).

[Unreleased]: https://github.com/borisovcode/gitflow-navigator/compare/v1.5.0...HEAD
[1.5.0]: https://github.com/borisovcode/gitflow-navigator/compare/v1.4.3...v1.5.0
[1.4.3]: https://github.com/borisovcode/gitflow-navigator/compare/v1.4.2...v1.4.3
[1.4.2]: https://github.com/borisovcode/gitflow-navigator/compare/v1.4.1...v1.4.2
[1.4.1]: https://github.com/borisovcode/gitflow-navigator/compare/v1.4.0...v1.4.1
[1.4.0]: https://github.com/borisovcode/gitflow-navigator/compare/v1.3.0...v1.4.0
[1.3.0]: https://github.com/borisovcode/gitflow-navigator/compare/v1.2.1...v1.3.0
[1.2.1]: https://github.com/borisovcode/gitflow-navigator/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/borisovcode/gitflow-navigator/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.5...v1.1.0
[1.0.5]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.4...v1.0.5
[1.0.4]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.3...v1.0.4
[1.0.3]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.2...v1.0.3
[1.0.2]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.1...v1.0.2
[1.0.1]: https://github.com/borisovcode/gitflow-navigator/compare/v1.0.0...v1.0.1
[1.0.0]: https://github.com/borisovcode/gitflow-navigator/releases/tag/v1.0.0
