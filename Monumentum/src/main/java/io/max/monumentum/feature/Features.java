package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.feature.chat.enhancer.ChatEnhancerFeature;
import io.max.monumentum.feature.content.ContentTrackerFeature;
import io.max.monumentum.feature.huds.HideActionBarFeature;
import io.max.monumentum.feature.huds.HideHeldItemTooltipFeature;
import io.max.monumentum.feature.huds.MultiloadHudFeature;
import io.max.monumentum.feature.huds.effects.EffectsHudFeature;
import io.max.monumentum.feature.poi.PoiStopwatchFeature;
import io.max.monumentum.feature.inventories.EnderChestSearchFeature;
import io.max.monumentum.feature.inventories.RightClickPreventionFeature;
import io.max.monumentum.feature.inventories.buttons.InventoryButtonsFeature;
import io.max.monumentum.feature.itemoverlays.BookOfSoulsItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.CZAscensionSelectorItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.CelestialGemUsedItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.CharmPowerItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.FishTierItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.InjectorsShulkerItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.LimeTesseractAnvilCountItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.LoomFirmamentCountItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.LootboxItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.PlaceholderCountItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.QuiverCountItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.RarityBackdropItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.TreasureTreeItemOverlayFeature;
import io.max.monumentum.feature.itemoverlays.YellowTesseractSpecializationItemOverlayFeature;
import io.max.monumentum.feature.vitals.PlayerVitalsFeature;
import io.max.monumentum.feature.optigui.OptiguiMonumentaFixFeature;
import io.max.monumentum.feature.predictions.multitool.MultitoolPredictionFeature;
import io.max.monumentum.feature.tablist.MonumentumTablistFeature;
import io.max.monumentum.hud.MonumentumHud;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.Identifier;

public final class Features {
  private static final List<Supplier<? extends Feature>> ALL =
      List.of(
          BookOfSoulsItemOverlayFeature::new,
          ChatEnhancerFeature::new,
          CelestialGemUsedItemOverlayFeature::new,
          CharmPowerItemOverlayFeature::new,
          CompassWaypointFeature::new,
          ContentTrackerFeature::new,
          CrimsonContractSwitchReminderFeature::new,
          CZAscensionSelectorItemOverlayFeature::new,
          EffectsHudFeature::new,
          EnderChestSearchFeature::new,
          ExcavatorHighlightFeature::new,
          FirmamentAntighostFeature::new,
          FishTierItemOverlayFeature::new,
          HideActionBarFeature::new,
          HideHeldItemTooltipFeature::new,
          HideSpawnerEntitiesFeature::new,
          InfinitePotionFeature::new,
          InjectorsShulkerItemOverlayFeature::new,
          InventoryButtonsFeature::new,
          ItemCooldownFeature::new,
          LimeTesseractAnvilCountItemOverlayFeature::new,
          LoomFirmamentCountItemOverlayFeature::new,
          LootboxItemOverlayFeature::new,
          MiddleClickPlayerFeature::new,
          MonumentumTablistFeature::new,
          MultiloadHudFeature::new,
          MultitoolPredictionFeature::new,
          OptiguiMonumentaFixFeature::new,
          PlaceholderCountItemOverlayFeature::new,
          PlayerVitalsFeature::new,
          PoiStopwatchFeature::new,
          QuiverCountItemOverlayFeature::new,
          RarityBackdropItemOverlayFeature::new,
          RightClickPreventionFeature::new,
          TeamRemovalFixFeature::new,
          TreasureTreeItemOverlayFeature::new,
          YellowTesseractSpecializationItemOverlayFeature::new);

  private Features() {}

  public static void startAll(MonumentumHud hud) {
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
        String mod = feature.requiredMod();
        if (mod != null && !FabricLoader.getInstance().isModLoaded(mod)) {
          LOGGER.info("Feature {} is off, it needs {}", feature.id(), mod);
          continue;
        }
        if (feature instanceof HudFeature element) {
          hud.add(element);
        }
        if (feature instanceof ItemOverlayFeature overlay) {
          ItemOverlays.add(overlay);
        }
        feature.bind();
      } catch (RuntimeException | LinkageError e) {
        LOGGER.error("Feature {} can't be started", feature.id(), e);
      }
    }
  }
}
