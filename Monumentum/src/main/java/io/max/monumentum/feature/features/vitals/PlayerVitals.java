package io.max.monumentum.feature.features.vitals;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

record PlayerVitals(int health, int maxHealth, int absorption, float percent, boolean onFire, boolean inLava) {
  static PlayerVitals of(PlayerEntity player) {
    float max = player.getMaxHealth();
    float percent = max > 0 ? Math.max(0f, Math.min(1f, player.getHealth() / max)) : 1f;
    return new PlayerVitals(
        (int) player.getHealth(),
        (int) max,
        (int) player.getAbsorptionAmount(),
        percent,
        player.isOnFire(),
        player.isInLava());
  }

  float scale() {
    return (1.4f - percent) * 2.5f;
  }

  Text label() {
    MutableText text = Text.literal(String.valueOf(health)).formatted(healthColor());
    if (absorption >= 1) {
      text.append(Text.literal("+" + absorption).formatted(Formatting.GRAY));
    }
    text.append(Text.literal("/" + maxHealth).formatted(Formatting.DARK_GRAY));
    if (onFire || inLava) {
      text.append(Text.literal((onFire ? "🔥" : "") + (inLava ? "❗" : "")).formatted(Formatting.GRAY));
    }
    return text;
  }

  private Formatting healthColor() {
    if (percent > 0.80f) return Formatting.WHITE;
    if (percent > 0.50f) return Formatting.YELLOW;
    if (percent > 0.30f) return Formatting.RED;
    return Formatting.DARK_RED;
  }
}
