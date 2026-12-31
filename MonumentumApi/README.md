# MonumentumApi

A client-side Fabric library mod for Minecraft 1.20.4. It reads the packets the Monumenta server sends to the client. Your mod can then ask it for the player's shard, class, abilities, effects, silence and strike chests.

- [Adding it to your mod↗](#adding-it-to-your-mod)
- [Basics↗](#basics)
- [Shards↗](#shards)
- [Class and abilities↗](#class-and-abilities)
  - [Ability↗](#ability)
- [Effects↗](#effects)
- [Silence↗](#silence)
- [Strike chests↗](#strike-chests)
- [Server info↗](#server-info)
- [Events↗](#events)
  - [What changed about an ability↗](#what-changed-about-an-ability)
- [Using another shard list↗](#using-another-shard-list)
- [Config file↗](#config-file)

## Adding it to your mod

With JitPack, in `build.gradle`:

```groovy
repositories {
    maven { url = uri('https://jitpack.io') }
}

dependencies {
    modImplementation 'com.github.gradleuu.Monumentum:MonumentumApi:api-v3.1.0'
}
```

[GitHub Packages↗](https://github.com/gradleuu/Monumentum/packages/3458904) has it too, as `io.max:monumentumapi:3.1.0`.

Players need MonumentumApi installed as well. To ship it inside your mod instead, add this next to `modImplementation`:

```groovy
include 'com.github.gradleuu.Monumentum:MonumentumApi:api-v3.1.0'
```

## Basics

Get every service from `MonumentumApi`:

| Method | Gives you |
|---|---|
| [`shards()`↗](#shards) | Current shard and world, and the list of all shards |
| [`playerClass()`↗](#class-and-abilities) | Class, specialization and abilities |
| [`effects()`↗](#effects) | Active Monumenta effects |
| [`status()`↗](#silence) | Whether the player is silenced |
| [`strikes()`↗](#strike-chests) | Chests in the current strike, or another place the server sends them for |
| [`serverInfo()`↗](#server-info) | One setting the server sends when the player joins |

```java
ShardContext context = MonumentumApi.shards().context();
```

> [!CAUTION]
> **Don't call these while your mod is starting.** They throw `IllegalStateException` until MonumentumApi has started, and it may start after your mod. Call them later, for example in an event, every tick or while drawing.
>
> Registering [events↗](#events) in your initializer is fine.
>
> `MonumentumApi.find(ClassApi.class)` gives an empty `Optional` instead of throwing. It doesn't wait for the service, so if it's empty, ask again later.

> [!IMPORTANT]
> **Nothing is `null`.** When something isn't known, you get an empty value such as `Shard.UNKNOWN`, `ClassInfo.NONE` or an empty list.
> 
> **Time left counts down by itself.** The server says once how long something lasts, and methods like `remainingTicks()` count from there. You can call them every frame. All times are in game ticks, 20 per second.
>
> **Other values don't change after you get them.** When the server sends something new, MonumentumApi makes a new object. Ask for it again instead of keeping an old one.

## Shards

```java
ShardContext context = MonumentumApi.shards().context();

context.shard().displayName();   // "Architect's Ring"
context.shardId().name();        // "ring"
context.shardId().region();      // "eu" for ring-eu-11, "" if there is no region
context.shardId().instance();    // 2 for ring-2, 11 for ring-eu-11, -1 if there is no number
context.content();               // the strike the player is in, for example
```

A `ShardContext` has four parts:

| Part | Meaning |
|---|---|
| `shardId()` | Name, region and number of the server the player is on, like `ring-2` or `ring-eu-11` |
| `shard()` | Details of that shard from the shard list, or `Shard.UNKNOWN` |
| `world()` | Name and number of the world the player is in |
| `content()` | The entry in the shard list that has the world's name, for example a strike. `Shard.UNKNOWN` if there is none |

`isComplete()` is `true` once `shard()` and `world()` are both known. The shard doesn't need a number, and `content()` can still be unknown. Between two shards everything is `UNKNOWN`.

> [!IMPORTANT]
> The world can change without the shard changing, for example when the player enters a strike. Take all parts from one `ShardContext` so that they match each other.
>
> Not every shard has a region or a number, so check `hasRegion()` and `hasInstance()` before you use `region()` and `instance()`.

You can also look up any shard by name, without its region and number:

```java
Shard ring = MonumentumApi.shards().byId("ring");
Collection<Shard> all = MonumentumApi.shards().all();
```

A `Shard` has an `id`, `displayName`, `type` (`OVERWORLD`, `DUNGEON` or `STRIKE`), `maxChests` and `emoji`.

> [!WARNING]
> `Shard.UNKNOWN` has the type `OVERWORLD`. Check `isUnknown()` before you look at `type()`.

> [!NOTE]
> MonumentumApi downloads the list when the game starts, so the list is empty until the download finishes. If the download fails, the list stays empty until the game restarts.
>
> Without the list, `shard()` and `content()` are unknown and `ShardEnterCallback` isn't called.
>
> The emoji only shows correctly with Monumentum's font.

## Class and abilities

```java
ClassInfo info = MonumentumApi.playerClass().current();

info.name();                     // "Scout"
info.playerClass();              // Optional<PlayerClass>, here PlayerClass.SCOUT
info.specialization();           // Optional<Specialization>, its name() is "Ranger" or "Hunter"
info.has("Swiftness");
info.ability("Swiftness");       // Optional<Ability>
info.abilities();                // all of them, in the server's order
```

> [!IMPORTANT]
> The server doesn't send the class name on its own. Each ability says which class it belongs to, and MonumentumApi uses the most common one. If no ability says, the name is `"unknown"`.
> 
> The list doesn't have every skill. The server only sends abilities with a cooldown or charges, and a few passives.
> 
> MonumentumApi finds the specialization by its two abilities. It is empty if the player hasn't picked one, or if the server sends neither ability.
> 
> `current()` returns the same object until the server sends an update. That happens often, for example when an ability is used. To know when the class or the list of abilities changes, use `ClassChangeCallback`.
> 
> The class stays when the player changes shard. It is `ClassInfo.NONE` before the server sends it, when the server sends no abilities, and after the player disconnects.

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
| `charges()`, `maxCharges()` | Current and maximum charges |
| `hasCharges()` | Whether charges are worth showing. An ability with a cooldown and one charge doesn't count |
| `mode()` | Current mode, if it has one |
| `isPassive()` | It has no cooldown and no charges |
| `isReady()` | It's off cooldown, or has a charge left. Always `false` for a passive |

> [!TIP]
> `isReady()` doesn't check for [silence↗](#silence). To know whether the player can really use the ability, check both:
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
    effect.positive();         // true if it's good for the player
    effect.remainingTicks();
}
```

These are Monumenta's own effects, not vanilla potion effects. The list has the highest `displayPriority()` first, then goes by name.

> [!NOTE]
> Two effects can have the same name, so use `id()` to tell them apart. `equals` ignores the time left.
>
> The list is empty while the player moves between shards. `EffectsChangeCallback` is called with an empty list then, and again when the server resends the effects.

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
    chests.limit();              // maximum chests in this place
    chests.count();              // opened so far, empty if the server hasn't said
}
```

> [!IMPORTANT]
> This is `StrikeChests.NONE` until the server sends the numbers for the place the player is in. It can also send them outside strikes, so check `context.content().type()` if you only want strikes. Check `isKnown()` before you use the numbers.

## Server info

```java
ServerInfo info = MonumentumApi.serverInfo().info();

info.known();                    // whether the server has sent it
info.allowPublicizeContent();    // false until then
```

The server sends this once, when the player joins. We haven't found an explanation from Monumenta of what `allowPublicizeContent` covers, so ask them before you rely on it.

## Events

These are Fabric events. Register them in your client initializer:

```java
ShardEnterCallback.EVENT.register(context -> {
    if (context.content().type() == ShardType.STRIKE) {
        // the player entered a strike
    }
});
```

| Event | Your code gets | Called when |
|---|---|---|
| `ShardEnterCallback` | `context` | The player arrived and the shard and world are both known |
| `ShardLeaveCallback` | `context` | The player left a shard that `ShardEnterCallback` reported, or disconnected |
| `ShardChangeCallback` | `previous, current` | Any part of the `ShardContext` changed, including every step in between |
| `ClassChangeCallback` | `previous, current` | The class, the list of abilities, or an ability's full cooldown or maximum charges changed |
| `AbilityChangeCallback` | `change` | One ability changed, see [what changed↗](#what-changed-about-an-ability) |
| `EffectsChangeCallback` | `previous, current` | An effect was added, removed or changed. **Not** when it is only renewed |
| `StatusChangeCallback` | `change` | The player became silenced or stopped being silenced. `change.kind()` is `SILENCED` or `UNSILENCED` |
| `StrikeChestsChangeCallback` | `previous, current` | The chest numbers changed |
| `ServerInfoChangeCallback` | `previous, current` | The server info arrived or was cleared |

> [!WARNING]
> All of them run on the client thread, so don't do slow work in them.

A countdown doesn't call them every tick. Use the methods for the time left instead.

> [!TIP]
> For shards you usually want `ShardEnterCallback` and `ShardLeaveCallback`. They are also called when only the world changes, for example when the player enters or leaves a strike. Compare `shardId()` if you only care about the shard.
>
> In `ShardLeaveCallback`, use the context you receive. `MonumentumApi.shards().context()` already has the new place.

### What changed about an ability

`AbilityChangeCallback` gives you one `AbilityChange` per ability, at most once per tick. `change.previous()` and `change.current()` are `Optional<Ability>`. The first is empty when the ability was added, the second when it was removed.

One change can have several kinds:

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
        // change.name() came off cooldown
    }
});
```

> [!NOTE]
> For an ability with several charges, coming off cooldown isn't the same as being ready. It can be used while it's on cooldown if it has a charge left. If its next cooldown starts right away, you only get `CHARGES`.
>
> The time left in `previous()` counts down too, so check the kinds instead of comparing times.

> [!TIP]
> Network delay can look like a cooldown cut of one or two ticks, so ignore cuts that small.

## Using another shard list

The shard list is a JSON file that MonumentumApi downloads. Your mod can add another address for it, in one of two ways:

| Method | What it does |
|---|---|
| `prepend` | Your file is tried first and replaces MonumentumApi's list, for every installed mod |
| `append` | Your file is a backup. It is only read if the addresses before it fail |

> [!IMPORTANT]
> Lists are never merged. To add or change one shard, copy the [whole list↗](https://gradleuu.github.io/Monumentum/api/shards.json), edit it and use `prepend`.

> [!WARNING]
> This part is experimental and may change.

```java
public class ExampleEntrypoint implements MonumentumEntrypoint {
    @Override
    public void configureSources(ApiSources sources) {
        sources.prepend(ApF.SHARDS, URI.create("https://example.com/shards.json"));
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
    A["Files added with prepend"] --> B["MonumentumApi's own file, or baseUrl from the config"] --> C["Files added with append"] --> D["shardMirrors from the config"]
```

It uses the first file that downloads and has at least one valid shard, and ignores the rest. A shard missing from that file is `Shard.UNKNOWN`, and `ShardEnterCallback` isn't called for it. Only `https://` addresses are allowed.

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

You can create `config/monumentum-api.json`. It is read when the game starts. Both settings are optional:

```json
{
    "baseUrl": "https://example.com/monumentum/",
    "shardMirrors": [ "https://example.com/shards.json" ]
}
```

| Setting | What it does |
|---|---|
| `baseUrl` | Replaces the address of the folder MonumentumApi downloads `shards.json` from |
| `shardMirrors` | More addresses for `shards.json`, tried after [every other one↗](#using-another-shard-list) |

Both only accept `https://` addresses.

> [!TIP]
> While developing, `-Dmonumentum.api=http://localhost:8080/` replaces `baseUrl` and also allows `http://`.
