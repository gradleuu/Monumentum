# Contributing to Monumentum

Bug reports, ideas and pull requests are welcome. I work on Monumentum mostly for my own use, so I may turn down a feature even if it works well.

## Reporting a bug or suggesting a feature

[Open an issue](https://github.com/gradleuu/Monumentum/issues/new/choose) and pick a template. Search the existing issues first.

Report Potentia problems in the [Potentia repository](https://github.com/gradleuu/Potentia/issues).

## Setting up the project

You need Git and JDK 21. Potentia is a Git submodule, so clone with `--recurse-submodules`:

```bash
git clone --recurse-submodules https://github.com/gradleuu/Monumentum.git
```

If you already cloned without it, run this in the project folder:

```bash
git submodule update --init
```

The repository contains three mods:

| Folder | Contents |
|---|---|
| `Monumentum` | The main mod |
| `MonumentumApi` | The library that reads the server's messages. See its [README](../MonumentumApi/README.md) |
| `Potentia` | The ability HUD, from its own repository |

## Building and running

Build every mod:

```bash
./gradlew build
```

Gradle puts the main mod's jar in `Monumentum/build/libs/`.

Start Minecraft with Monumentum:

```bash
./gradlew :Monumentum:runClient
```

The development client includes [DevAuth](https://github.com/DJtheRedstoner/DevAuth), which signs in to your Minecraft account so you can join Monumenta. Add `-Ddevauth.enabled=true` to the JVM arguments of your run configuration to turn it on.

## Making a change
Follow [Monumenta's](https://www.playmonumenta.com/) rules. I won't accept features/changes that break them.

## Opening a pull request

1. Create a branch from `master`.
2. Keep the pull request to one fix or feature.
3. Run `./gradlew build` and test the change in the game.
4. Describe what changed and how you tested it. Add a screenshot if the change is visible in the game.

Don't change the version numbers in `gradle.properties`. I update them when I make a release.

Your contribution will use the project's [BSD-3-Clause license](../LICENSE.txt).
