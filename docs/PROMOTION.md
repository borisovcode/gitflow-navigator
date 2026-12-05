# Promotion playbook

Text-only plan for promoting Gitflow Navigator. No video assets are required.

## Positioning

Gitflow Navigator is a maintained fork of the abandoned **Git Flow Integration**
plugin. It keeps the familiar Git Flow UI and brings it to current IntelliJ-based
IDEs, with support for both **git-flow AVH** and **git-flow-next**.

The short version:

> Git Flow Integration hasn't shipped since 2021 and no longer works on current
> IntelliJ IDEs. Gitflow Navigator is the same workflow, ported to 2025.3-2026.3,
> free and open source.

## Audience

1. Users of the original Git Flow Integration who upgraded and lost the plugin.
2. Teams using git-flow in IntelliJ IDEA, WebStorm or PyCharm.
3. Users of git-flow-next who want an IDE UI.
4. PhpStorm users who follow the same jetbrains.gitflow workflow.

## Channels

| Channel | What to post |
| --- | --- |
| JetBrains Marketplace | The listing itself: name, description, screenshots, tags, changelog, reviews. |
| GitHub | README, releases, topics, issue answers. |
| Reddit | r/JetBrains, r/IntelliJIDEA, r/webstorm, r/PHP, r/java. |
| Habr / Telegram | Russian text, screenshots, migration story. |
| X / Mastodon / LinkedIn | Short post with the Marketplace link. |
| Original plugin threads | Helpful answers where users report that Git Flow Integration broke on 2026.x. |

## Review ask

When a user confirms that the plugin works, ask for a Marketplace rating. Do not
ask for a specific score. Ratings affect placement in Marketplace search.

## English launch post (short)

> Git Flow Integration hasn't shipped since 2021 and doesn't work on IntelliJ
> 2025.3-2026.3. I maintain **Gitflow Navigator** — the same Git Flow UI, ported to
> current IDEs, with git-flow AVH and git-flow-next support. Free and open source:
> https://plugins.jetbrains.com/plugin/36165-gitflow-navigator

## English launch post (long)

> **Git Flow Integration is abandoned. Here is a maintained replacement.**
>
> The last release of Git Flow Integration was 0.7.7 in August 2021. It no longer
> runs on current IntelliJ-based IDEs, and the compatibility fixes offered upstream
> have not been merged.
>
> **Gitflow Navigator** keeps the UI developers already know and brings it to
> IntelliJ Platform 2025.3 through 2026.3 (build 253+):
>
> - feature, release, hotfix and bugfix branches;
> - start, finish, publish and track from the Git menu or the status bar;
> - a Branch list to switch between existing git-flow branches;
> - a finish preview: which branches will be merged, which tag will be created,
>   whether the branch will be deleted;
> - restore a finished branch at the commit it pointed to;
> - safety checks for merges, rebases, detached HEAD, missing remotes and dirty
>   trees;
> - readable errors instead of "look at the console";
> - task integration and per-branch options stored in `.idea/gitflowNavigator.xml`;
> - both git-flow AVH and git-flow-next.
>
> Existing git-flow repositories are detected automatically; no re-initialisation
> is needed.
>
> Install from the JetBrains Marketplace, search for **Gitflow Navigator**, or use
> the direct link:
> https://plugins.jetbrains.com/plugin/36165-gitflow-navigator
>
> Free, Apache 2.0, source: https://github.com/borisovcode/gitflow-navigator

## Russian launch post

> **Git Flow Integration больше не работает в актуальных IntelliJ IDE. Вот поддерживаемая замена.**
>
> Последний релиз Git Flow Integration — 0.7.7 в августе 2021. На актуальных
> IntelliJ IDE плагин не запускается, а совместимость в upstream так и не влили.
>
> **Gitflow Navigator** сохраняет привычный UI и поддерживает:
>
> - feature / release / hotfix / bugfix;
> - start, finish, publish и track из меню Git или статус-бара;
> - список существующих git-flow-веток и переключение в один клик;
> - предпросмотр finish: какие ветки будут слиты, какой тег создан, будет ли
>   удалена ветка;
> - восстановление удалённой ветки на коммите, где она была;
> - проверки перед операцией: merge/rebase, detached HEAD, отсутствие remote,
>   грязное дерево;
> - читаемые ошибки вместо «смотрите консоль»;
> - интеграцию с задачами и настройки в `.idea/gitflowNavigator.xml`;
> - git-flow AVH и git-flow-next.
>
> Существующие git-flow-репозитории определяются автоматически, повторная
> инициализация не нужна.
>
> Установка: JetBrains Marketplace → **Gitflow Navigator**, или напрямую:
> https://plugins.jetbrains.com/plugin/36165-gitflow-navigator
>
> Бесплатно, Apache 2.0, исходники: https://github.com/borisovcode/gitflow-navigator

## Reply for issue threads

> The original plugin has not been updated since 2021 and does not run on current
> IDEs. I maintain a fork that keeps the same UI and works on 2025.3-2026.3:
> https://plugins.jetbrains.com/plugin/36165-gitflow-navigator
>
> It detects existing git-flow repositories, supports both git-flow AVH and
> git-flow-next, and has a finish preview plus branch restore. If it helps, a
> Marketplace rating is appreciated.

## Checklist

- [ ] Marketplace listing is live and points to the GitHub source.
- [ ] README has the migration section and the Marketplace link.
- [ ] Screenshots are current.
- [ ] GitHub release notes mention the supported IDE versions.
- [ ] CI builds the plugin on every push.
- [ ] Profile README links the plugin.
- [ ] Three to five early users asked for a Marketplace rating.
- [ ] Repeat the compatibility check for every new IDE release.

## Metrics

Track weekly:

- Marketplace downloads and ratings;
- GitHub stars and issues;
- installs from the custom repository (if any);
- which channel produced the first external issue.

The main goal for the next month is the first **100 Marketplace downloads** and
the first **three ratings**.
