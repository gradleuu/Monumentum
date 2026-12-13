[![Release](https://github.com/gradleuu/Monumentum/actions/workflows/release.yml/badge.svg)](https://github.com/gradleuu/Monumentum/actions/workflows/release.yml)
[![Release API](https://github.com/gradleuu/Monumentum/actions/workflows/release-api.yml/badge.svg)](https://github.com/gradleuu/Monumentum/actions/workflows/release-api.yml)
[![DeepWiki](https://img.shields.io/badge/DeepWiki-gradleuu%2FMonumentum-blue.svg?logo=data:image/png;base64,iVBORw0KGgoAAAANSUhEUgAAACwAAAAyCAYAAAAnWDnqAAAAAXNSR0IArs4c6QAAA05JREFUaEPtmUtyEzEQhtWTQyQLHNak2AB7ZnyXZMEjXMGeK/AIi+QuHrMnbChYY7MIh8g01fJoopFb0uhhEqqcbWTp06/uv1saEDv4O3n3dV60RfP947Mm9/SQc0ICFQgzfc4CYZoTPAswgSJCCUJUnAAoRHOAUOcATwbmVLWdGoH//PB8mnKqScAhsD0kYP3j/Yt5LPQe2KvcXmGvRHcDnpxfL2zOYJ1mFwrryWTz0advv1Ut4CJgf5uhDuDj5eUcAUoahrdY/56ebRWeraTjMt/00Sh3UDtjgHtQNHwcRGOC98BJEAEymycmYcWwOprTgcB6VZ5JK5TAJ+fXGLBm3FDAmn6oPPjR4rKCAoJCal2eAiQp2x0vxTPB3ALO2CRkwmDy5WohzBDwSEFKRwPbknEggCPB/imwrycgxX2NzoMCHhPkDwqYMr9tRcP5qNrMZHkVnOjRMWwLCcr8ohBVb1OMjxLwGCvjTikrsBOiA6fNyCrm8V1rP93iVPpwaE+gO0SsWmPiXB+jikdf6SizrT5qKasx5j8ABbHpFTx+vFXp9EnYQmLx02h1QTTrl6eDqxLnGjporxl3NL3agEvXdT0WmEost648sQOYAeJS9Q7bfUVoMGnjo4AZdUMQku50McDcMWcBPvr0SzbTAFDfvJqwLzgxwATnCgnp4wDl6Aa+Ax283gghmj+vj7feE2KBBRMW3FzOpLOADl0Isb5587h/U4gGvkt5v60Z1VLG8BhYjbzRwyQZemwAd6cCR5/XFWLYZRIMpX39AR0tjaGGiGzLVyhse5C9RKC6ai42ppWPKiBagOvaYk8lO7DajerabOZP46Lby5wKjw1HCRx7p9sVMOWGzb/vA1hwiWc6jm3MvQDTogQkiqIhJV0nBQBTU+3okKCFDy9WwferkHjtxib7t3xIUQtHxnIwtx4mpg26/HfwVNVDb4oI9RHmx5WGelRVlrtiw43zboCLaxv46AZeB3IlTkwouebTr1y2NjSpHz68WNFjHvupy3q8TFn3Hos2IAk4Ju5dCo8B3wP7VPr/FGaKiG+T+v+TQqIrOqMTL1VdWV1DdmcbO8KXBz6esmYWYKPwDL5b5FA1a0hwapHiom0r/cKaoqr+27/XcrS5UwSMbQAAAABJRU5ErkJggg==)](https://deepwiki.com/gradleuu/Monumentum)

### About Monumentum
<p align="justify">
  Monumentum is an <strong>unofficial</strong>, client-side Fabric mod built specifically for the <a href="https://www.playmonumenta.com/">Monumenta Complete-the-Monument MMORPG↗</a> server. It adds features made specifically for that server's gameplay. While feedback and feature suggestions are more than welcome, this project remains a personal tool at its core. It was originally developed solely for my own use before being made publicly available; consequently, development priorities, updates, and overall maintenance are driven *mostly by my own needs.</p>
<p align="justify">
If future Monumenta's rules update alters the legality of certain features, it remains your responsibility to disable those features or remove the mod until an update is published. Monumentum is <b>use-at-your-own-risk</b>. Even though its features are designed to stay within Monumenta's rules - some may or not fall into gray areas. Therefore, I'm not responsible for any bans resulting from misuse. 

Monumentum is <b>not</b> affiliated with Team Monumenta - Monumentum is only tested and designed to work on their server, Monumenta.</p>


> [!WARNING]
> Monumentum is not compatible with the [UMM's](https://github.com/Njol/UnofficialMonumentaMod) ability HUD and I believe some of its other functionality. For this I've made a mod [Potentia](https://github.com/gradleuu/Potentia/) as an alternative for it, with some of my own tweaks and additional functionality.

### API
Monumentum exposes most of its data through [MonumentumApi](https://github.com/gradleuu/Monumentum/packages/3458904), a small library mod other mods can depend on. It versions independently of the mod itself (`monumentum_api_version` in `gradle.properties`).

#### Read data
```java
ShardApi shards = MonumentumApi.shards();
StatusApi status = MonumentumApi.status();
...
```
Each accessor throws `IllegalStateException` if Monumentum hasn't started yet, so don't call these during your own mod's init.

#### Including your own data sources
To have Monumentum pull shard data from your own source, implement `MonumentumEntrypoint` and register it under the `monumentum` entrypoint key:

> [!NOTE]
> `MonumentumApi` services aren't registered yet inside `configureSources` so don't call them there.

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
    "monumentum": [ "com.example.ExampleEntrypoint" ]
}
```
