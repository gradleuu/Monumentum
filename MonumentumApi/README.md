# MonumentumApi

A client-side Fabric library mod for Minecraft 1.20.4. It reads the messages the Monumenta server sends to the client. Your mod can then ask it for the player's shard, class, abilities, effects, silence and strike chests.

- [Adding it to your mod](#adding-it-to-your-mod)
- [Basics](#basics)
- [Shards](#shards)
- [Class and abilities](#class-and-abilities)
  - [Ability](#ability)
- [Effects](#effects)
- [Silence](#silence)
- [Strike chests](#strike-chests)
- [Server info](#server-info)
- [Events](#events)
  - [What changed about an ability](#what-changed-about-an-ability)
- [Your own shard data](#your-own-shard-data)
- [Config file](#config-file)

## Adding it to your mod

With JitPack, in `build.gradle`:

```groovy
repositories {
    maven { url = uri('https://jitpack.io') }
}

dependencies {
    modImplementation 'com.github.gradleuu.Monumentum:MonumentumApi:api-v3.0.0'
}
```

[GitHub Packages](https://github.com/gradleuu/Monumentum/packages/3458904) has it too, as `io.max:monumentumapi:3.0.0`.

Optionally add it to your `fabric.mod.json`:

```json
"depends": {
    "monumentum-api": ">=3.0.0"
}
```

## Basics

Get every service from `MonumentumApi`:

| Method | Gives you |
|---|---|
| [`shards()`](#shards) | Current shard and world, and the list of all shards |
| [`playerClass()`](#class-and-abilities) | Class, specialization and abilities |
| [`effects()`](#effects) | Active Monumenta effects |
| [`status()`](#silence) | Whether the player is silenced |
| [`strikes()`](#strike-chests) | Chests in the current strike |
| [`serverInfo()`](#server-info) | What the server allows |

```java
ShardContext context = MonumentumApi.shards().context();
```

> [!CAUTION]
> **Don't call these while your mod is starting.** They throw `IllegalStateException` until MonumentumApi has started, and it may start after your mod. Registering [events](#events) in your initializer is fine. If you can't be sure, use `find`, which gives an `Optional`:
> 
> ```java
> MonumentumApi.find(ClassApi.class).ifPresent(api -> ...);
> ```

> [!IMPORTANT]
> **Nothing is `null`.** When something isn't known, you get an empty value such as `Shard.UNKNOWN`, `ClassInfo.NONE` or an empty list.
> 
> **Time left counts down by itself.** The server says once how long something lasts, and methods like `remainingTicks()` count from there. You can call them every frame. All times are in game ticks, 20 per second.
>
> **Other values don't change after you get them.** When the server sends something new, the API makes a new object. Ask the API again instead of keeping an old one.

## Shards

```java
ShardContext context = MonumentumApi.shards().context();

context.shard().displayName();   // "Architect's Ring"
context.shardId().name();        // "ring"
context.shardId().instance();    // 2, for ring-2
context.content();               // the strike or other special place, if any
```

A `ShardContext` has four parts:

| Part | Meaning |
|---|---|
| `shardId()` | Name and number of the server the player is on, like `ring-2` |
| `shard()` | Details of that shard from the shard list |
| `world()` | Name and number of the world the player is in |
| `content()` | Details of the special place that world belongs to, or `Shard.UNKNOWN` |

`isComplete()` is `true` once the shard, shard number and world are all known. Between two shards everything is `UNKNOWN`.

> [!IMPORTANT]
> The world can change without the shard changing, for example when the player enters a strike. Take all parts from one `ShardContext` so that they match each other.
>
> Not every shard has a number, so check `hasInstance()` before you use `instance()`.

You can also look up any shard by name, without its number:

```java
Shard ring = MonumentumApi.shards().byId("ring");
Collection<Shard> all = MonumentumApi.shards().all();
```

A `Shard` has an `id`, `displayName`, `type` (`OVERWORLD`, `DUNGEON` or `STRIKE`), `maxChests` and `emoji`.

> [!NOTE]
> MonumentumApi downloads the list when the game starts, so the list is empty until the download finishes.
>
> The emoji needs Monumentum's font.

## Class and abilities

```java
ClassInfo player = MonumentumApi.playerClass().current();

player.name();                   // "Scout"
player.playerClass();            // Optional of PlayerClass.SCOUT
player.specialization();         // Optional, "Ranger" or "Hunter"
player.has("Swiftness");
player.ability("Swiftness");     // Optional<Ability>
player.abilities();              // all of them, in the server's order
```

> [!IMPORTANT]
> The server doesn't send the class name on its own. MonumentumApi takes the class that most abilities name. If no ability names one, the name is `"unknown"`.
> 
> The list doesn't have every skill. The server only sends abilities with a cooldown or charges, and a few passives.
> 
> MonumentumApi finds the specialization by its two abilities. It is empty if the server sends neither.
> 
> `current()` returns the same object until something changes. Compare it with `==` to know when to rebuild your own data.
> 
> The class stays when the player changes shard. It becomes `ClassInfo.NONE` when the player disconnects.

### Ability

| Method | Meaning |
|---|---|
| `name()`, `className()` | What it is and which class it belongs to |
| `cooldownTicks()` | Full cooldown, with the player's bonuses |
| `remainingCooldownTicks()`, `isOnCooldown()` | Cooldown left |
| `cooldownFraction()` | Cooldown left from 1 to 0, for drawing |
| `durationTicks()` | How long it runs in total, 0 if not known |
| `remainingDurationTicks()`, `isActive()` | Running time left |
| `durationFraction()` | Running time left from 1 to 0, for drawing |
| `charges()`, `maxCharges()` | Charges now, and the most it can hold |
| `hasCharges()` | Whether charges are worth showing. An ability with a cooldown and one charge doesn't count |
| `mode()` | Current mode, if it has one |
| `isPassive()` | It has no cooldown and no charges |
| `isReady()` | It can be used now. Doesn't check for [silence](#silence) |

> [!TIP]
> `isReady()` doesn't know about silence. Check both if you want to know whether the player can really use the ability:
>
> ```java
> boolean canUse = MonumentumApi.playerClass().ability("Swiftness")
>     .filter(Ability::isReady)
>     .isPresent() && !MonumentumApi.status().status().isSilenced();
> ```

## Effects

```java
for (Effect effect : MonumentumApi.effects().effects()) {
    effect.name();             // "Speed"
    effect.power();            // 12.5
    effect.percentage();       // true, so show it as 12.5%
    effect.positive();         // good or bad for the player
    effect.remainingTicks();
}
```

These are Monumenta's own effects, not vanilla potion effects. The list has the highest `displayPriority()` first, then goes by name.

> [!NOTE]
> Two effects can have the same name, so use `id()` to tell them apart. `equals` ignores the time left.
>
> The list is empty while the player moves between shards.

## Silence

```java
PlayerStatus status = MonumentumApi.status().status();

status.isSilenced();
status.silenceRemainingTicks();
status.silenceFraction();        // 1 to 0, for drawing
```

## Strike chests

```java
StrikeChests chests = MonumentumApi.strikes().chests();
if (chests.isKnown()) {
    chests.limit();              // most chests in this strike
    chests.count();              // opened so far, empty if the server didn't say
}
```

> [!IMPORTANT]
> Outside a strike this is `StrikeChests.NONE`. Check `isKnown()` before you use the numbers.

## Server info

`MonumentumApi.serverInfo().info()` has one setting, `allowPublicizeContent()`. The server sends it once, when the player joins. Until then it is `false`.

## Events

These are Fabric events. Register them in your client initializer:

```java
ShardEnterCallback.EVENT.register(context -> {
    if (context.content().type() == ShardType.STRIKE) {
        // the player entered a strike
    }
});
```

| Event | Called when |
|---|---|
| `ShardEnterCallback` | The player arrived and the shard, its number and the world are all known |
| `ShardLeaveCallback` | The player left a shard that `ShardEnterCallback` reported, or disconnected |
| `ShardChangeCallback` | Any part of the `ShardContext` changed, including every step in between |
| `ClassChangeCallback` | The class changed, or which abilities the player has, or an ability's full cooldown or most charges |
| `AbilityChangeCallback` | One ability changed, see [what changed](#what-changed-about-an-ability) |
| `EffectsChangeCallback` | An effect was added, removed or changed. **Not** when it is only renewed |
| `StatusChangeCallback` | The player became silenced or stopped being silenced |
| `StrikeChestsChangeCallback` | The chest numbers changed |
| `ServerInfoChangeCallback` | The server info arrived or was cleared |

> [!WARNING]
> All of them run on the client thread, so don't do slow work in them.

A countdown doesn't call them every tick. Use the methods for the time left instead.

> [!TIP]
> For shards you usually want `ShardEnterCallback` and `ShardLeaveCallback`. Entering a strike calls both, because the world changes.
>
> In `ShardLeaveCallback`, use the context you receive. `MonumentumApi.shards().context()` already has the new place.

### What changed about an ability

`AbilityChangeCallback` gives you one `AbilityChange` per ability, at most once per tick. One change can have several kinds:

| Kind | Meaning |
|---|---|
| `ADDED`, `REMOVED` | The player got or lost the ability |
| `CHARGES` | The number of charges changed |
| `MODE` | The mode changed |
| `ACTIVATED`, `DEACTIVATED` | It started or stopped running |
| `COOLDOWN_STARTED`, `COOLDOWN_ENDED` | It went on or came off cooldown |
| `COOLDOWN_REDUCED` | Its cooldown was cut. `cooldownReducedTicks()` says by how much |

```java
AbilityChangeCallback.EVENT.register(change -> {
    if (change.has(AbilityChange.Kind.COOLDOWN_ENDED)) {
        // change.name() is ready
    }
});
```

> [!TIP]
> Network delay can look like a cooldown cut of one or two ticks, so ignore cuts that small.

## Your own shard data

The shard list is a JSON file that MonumentumApi downloads. Your mod can add another address for it.

> [!WARNING]
> This part is experimental and may change.

```java
public class ExampleEntrypoint implements MonumentumEntrypoint {
    @Override
    public void configureSources(ApiSources sources) {
        sources.append(ApF.SHARDS, URI.create("https://example.com/shards.json"));
    }
}
```

```json
"entrypoints": {
    "monumentum-api": [ "com.example.ExampleEntrypoint" ]
}
```

MonumentumApi tries the addresses in this order:

```mermaid
flowchart LR
    A["prepend"] --> B["MonumentumApi's own"] --> C["append"] --> D["shardMirrors from the config"]
```

It uses the first file that works and ignores the rest. A shard missing from that file is `Shard.UNKNOWN`. Only `https://` addresses are allowed.

> [!CAUTION]
> Don't call `MonumentumApi` services in `configureSources`. They aren't ready yet.

<details>
<summary>What the file looks like</summary>

The file has one entry per shard, under the shard's name. `shardType` is `OVERWORLD`, `DUNGEON` or `STRIKE`. `maxChests` and `emoji` are optional.

```json
{
    "example": {
        "officialName": "Example Shard",
        "shardType": "DUNGEON",
        "maxChests": 10,
        "emoji": "\uE000"
    }
}
```

</details>

## Config file

You can create `config/monumentum-api.json`. Both settings are optional:

```json
{
    "baseUrl": "https://example.com/monumentum/",
    "shardMirrors": [ "https://example.com/shards.json" ]
}
```

| Setting | What it does |
|---|---|
| `baseUrl` | Replaces the address of the folder MonumentumApi downloads `shards.json` from |
| `shardMirrors` | More addresses for `shards.json`, tried after [every other one](#your-own-shard-data) |

Both only accept `https://` addresses.

> [!TIP]
> While developing, `-Dmonumentum.api=http://localhost:8080/` does the same as `baseUrl` and also allows `http://`.
