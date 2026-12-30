package io.max.monumentum.feature.content;

import static io.max.monumentum.feature.content.Counter.regex;
import static io.max.monumentum.feature.content.Counter.text;
import static io.max.monumentum.feature.content.MessageCounter.number;
import static io.max.monumentum.feature.content.MessageCounter.upTo;
import static io.max.monumentum.feature.content.MessageCounter.yesOrNo;

import io.max.monumentum.util.font.Glyph;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

final class Contents {
  private static final Map<String, List<Counter>> COUNTERS = new HashMap<>();

  static {
    content(
        "white",
        yesOrNo("cave_of_winds").yesOn(text("The Cave of Winds has been opened!")),
        upTo(2, "hawk_statues").icon(Glyph.TOTEM)
            .addOn(regex("The (?:first|second) Hawk Statue has been activated!")));
    content(
        "orange",
        upTo(2, "door_keys").icon(Glyph.DOOR).addOn(regex("Door Key #\\d has been activated!")));
    content(
        "magenta",
        upTo(9, "totems").icon(Glyph.TOTEM).addOn(regex("Totem\\s*\\d+ has been activated\\.")));
    content(
        "lime",
        upTo(4, "conduits").addOn(regex("The Curse of .+ has been removed from the undercity\\.")));
    content(
        "lightgray",
        upTo(3, "torches").addOn(text("A torch has been lit near the Sacred Mirror.")));
    content(
        "gray",
        upTo(6, "summoners")
            .icon(Glyph.SKULL)
            .addOn(text("The summoner falls with a deafening hiss.")),
        yesOrNo("pyramid").yesOn(text("The sound of grinding stones echo through the city.")));
    content(
        "cyan",
        upTo(2, "crystals")
            .icon(Glyph.RHOMBUS)
            .addOn(
                text(
                    "As the last power source is deactivated, the barrier crystal violently"
                        + " explodes.")));
    content(
        "indigo",
        upTo(4, "grappling_hook")
            .icon(Glyph.ANCHOR)
            .addOn(text("Your Grappling Hook's range has increased")),
        upTo(4, "minibosses")
            .icon(Glyph.SKULL)
            .readFrom(regex("The Locus Tower's seal (?:weakens|has broken)\\. \\[(\\d)/4]")));
    content(
        "forum",
        upTo(3, "campfires").addOn(text("The souls trapped in the flames have been released")),
        upTo(3, "chains")
            .addOn(
                text(
                    "The sounds of mechanisms in the distance rumble through the Forum's"
                        + " halls.")));

    content(
        "portal",
        upTo(350, "mobs")
            .icon(Glyph.SKULL)
            .readFrom(regex("S\\.O\\.U\\.L\\. Collected\\s*:\\s*(\\d+)/")));
    content(
        "ruin",
        upTo(450, "mobs")
            .icon(Glyph.SKULL)
            .readFrom(regex("Masked Killed\\s*:\\s*(\\d+)/")));

    Pattern roundStarts = regex("Starting round (\\d+)");
    content(
        "rush",
        number("round").readFrom(roundStarts),
        yesOrNo("break").yesOn(text("wants to take a break!")).clearOn(roundStarts));
    content(
        "gallery",
        number("round")
            .readFrom(roundStarts)
            .clearOn(regex("Starting (?!round ).+ in \\d+ seconds")));

    content("zenith", rooms("Zenith"));
    content("depths", rooms("Depths"));
  }

  private Contents() {}

  static List<Counter> of(String shardId) {
    return COUNTERS.getOrDefault(shardId, List.of());
  }

  private static void content(String shardId, Counter... counters) {
    COUNTERS.put(shardId, List.of(counters));
  }

  private static Counter[] rooms(String party) {
    String prefix = "^\\[" + party + " Party] ";
    Pattern roomSpawned = regex(prefix + "Spawned new .+ room");
    Pattern rewardFound = regex(prefix + "This room's .+ reward has been found!");
    Pattern floorCleared = regex(prefix + "You received a .+ for clearing the floor!");
    Pattern runOver = regex(prefix + "Sending you to loot room \\d");
    return new Counter[] {
      upTo(10, "rooms").icon(Glyph.DOOR).addOn(roomSpawned).clearOn(floorCleared, runOver),
      yesOrNo("room_reward").icon(Glyph.TROPHY).yesOn(rewardFound).clearOn(roomSpawned, runOver),
    };
  }
}
