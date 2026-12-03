# Contributing to Gitflow Navigator

Thanks for taking the time to contribute. This document describes the conventions
used in this repository.

## Language

This is an international, English-first project. Please write **everything in
English**:

- source code, identifiers, comments and Javadoc;
- commit messages and pull request descriptions;
- documentation (`README.md`, `CHANGELOG.md`, `docs/**`);
- issue reports and review comments.

Translations of user-facing UI strings are welcome as a separate feature
(see the roadmap), but the source of truth stays English.

## Commit messages

- One logical change per commit.
- Subject line in the imperative mood, at most 72 characters, no trailing period:
  `Fix branch name validation for spaces`.
- Add a blank line and a body explaining **why** the change is needed when the
  subject alone is not enough.
- Reference issues with `#123` when relevant.
- Keep the history readable: no `wip`, `fixes`, `update` as a subject.

## Building and testing

Requirements: JDK 25 and a `git flow` CLI (`git-flow` AVH or `git-flow-next`).

```bash
./gradlew test          # unit tests
./gradlew verifyPlugin  # Plugin Verifier against supported IDEs
./gradlew buildPlugin   # build the distributable ZIP
./gradlew runIde        # start a sandbox IDE with the plugin installed
```

If Gradle needs a proxy, configure it in `~/.gradle/gradle.properties`; the
repository itself must not contain machine-specific settings.

## Code guidelines

- Java 25, four-space indentation, braces on the same line.
- Follow the style of the surrounding code; do not reformat unrelated lines.
- Keep platform-specific logic out of action classes: actions handle UI and
  threading, `gitflow.GitflowImpl` builds CLI commands, `gitflow.settings`
  stores options.
- Do not run Git repositories or `git flow` synchronously on the EDT.
- New behaviour needs a unit test. Pure logic (parsing, flag mapping, option
  migration) is testable without an IDE instance — prefer that.
- Do not add reflection on platform internals. The single exception is
  `gitflow.GitFlowCommand`, which is documented and guarded; do not spread it.

## Pull requests

- Branch from `main`, keep the change focused.
- Make sure `./gradlew clean test verifyPlugin` passes locally.
- Update `CHANGELOG.md` under `## [Unreleased]` for user-visible changes.
- Describe the user-visible effect and how you verified it.

## License

By contributing you agree that your contributions are licensed under the
Apache License 2.0, the same license as this project.
