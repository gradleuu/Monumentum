package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.feature.features.compass.CompassWaypointFeature;
import io.max.monumentum.feature.features.*;
import io.max.monumentum.feature.features.effects.EffectsHudFeature;
import io.max.monumentum.feature.features.inventorybuttons.InventoryButtonsFeature;
import io.max.monumentum.feature.features.multitool.MultitoolPredictionFeature;
import io.max.monumentum.feature.features.optigui.OptiguiMonumentaFixFeature;
import io.max.monumentum.feature.features.tablist.MonumentumTablistFeature;
import io.max.monumentum.feature.features.vitals.PlayerVitalsFeature;
import io.max.monumentum.hud.MonumentumHud;
import io.max.monumentum.feature.features.chat.ChannelShortcutsFeature;
import io.max.monumentum.feature.features.chat.ChatEnhancerFeature;
import io.max.monumentum.util.Ticker;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.Identifier;

public final class Features {
  private static final List<Supplier<? extends Feature>> ALL =
      List.of(
          BoSOverlayFeature::new,
          ChannelShortcutsFeature::new,
          ChatEnhancerFeature::new,
          CelestialGemUsedOverlayFeature::new,
          CharmPowerOverlayFeature::new,
          CompassWaypointFeature::new,
          CrimsonContractSwitchReminderFeature::new,
          CZAscensionFeature::new,
          EffectsHudFeature::new,
          GuiCountOverlayFeature::new,
          InjectorsShulkerOverlayFeature::new,
          InventoryButtonsFeature::new,
          LimeTesseractAnvilCountFeature::new,
          LoomFirmamentCountFeature::new,
          LootboxFeature::new,
          MonumentumTablistFeature::new,
          MultiloadHudFeature::new,
          MultitoolPredictionFeature::new,
          OptiguiMonumentaFixFeature::new,
          PlayerVitalsFeature::new,
          RarityBackdropFeature::new,
          StrikeChestsHudFeature::new,
          TreasureScoreBonusOverlayFeature::new);

  private Features() {}

  public static void startAll(MonumentumHud hud, Ticker ticker) {
    Set<Identifier> used = new HashSet<>();
    for (Supplier<? extends Feature> create : ALL) {
      Feature feature;
      try {
        feature = create.get();
      } catch (RuntimeException | LinkageError e) {
        LOGGER.error("Feature can't be created", e);
        continue;
      }
      try {
        if (!used.add(feature.id())) {
          throw new IllegalStateException("the id " + feature.id() + " is used twice");
        }
        feature.start(hud, ticker);
      } catch (RuntimeException | LinkageError e) {
        LOGGER.error("Feature {} can't be started", feature.id(), e);
      }
    }
  }
}
