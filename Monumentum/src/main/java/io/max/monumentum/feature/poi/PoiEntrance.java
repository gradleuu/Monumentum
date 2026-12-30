package io.max.monumentum.feature.poi;

import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.util.math.Box;
import org.jetbrains.annotations.Nullable;

record PoiEntrance(String name, double distance) {
  private static final Pattern NAME = Pattern.compile("\\[\\[\\s*(.+?)\\s*]]");
  private static final Pattern DIFFICULTY = Pattern.compile("Difficulty\\s*:\\s*[✦✧]+");
  private static final double TEXT_SPREAD = 4;

  static @Nullable PoiEntrance nearest(ClientPlayerEntity player, double range) {
    ArmorStandEntity difficulty = nearestStand(player, range, DIFFICULTY);
    ArmorStandEntity name = difficulty == null ? null : nearestStand(difficulty, TEXT_SPREAD, NAME);
    if (name == null) {
      return null;
    }
    Matcher matcher = NAME.matcher(text(name));
    return matcher.matches()
        ? new PoiEntrance(matcher.group(1), player.distanceTo(difficulty))
        : null;
  }

  private static @Nullable ArmorStandEntity nearestStand(
      Entity center, double range, Pattern pattern) {
    Box box = center.getBoundingBox().expand(range);
    List<ArmorStandEntity> stands =
        center
            .getWorld()
            .getEntitiesByClass(
                ArmorStandEntity.class,
                box,
                stand ->
                    stand.hasCustomName()
                        && center.distanceTo(stand) <= range
                        && pattern.matcher(text(stand)).matches());
    return stands.stream().min(Comparator.comparingDouble(center::squaredDistanceTo)).orElse(null);
  }

  private static String text(ArmorStandEntity stand) {
    return stand.getCustomName() == null ? "" : stand.getCustomName().getString().trim();
  }
}
