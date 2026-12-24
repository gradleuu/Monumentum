package io.max.monumentum.feature;

import static io.max.monumentum.Monumentum.LOGGER;

import io.max.monumentum.feature.features.bos.BookOfSoulsItemOverlayFeature;
import io.max.monumentum.feature.features.celestialgem.CelestialGemUsedItemOverlayFeature;
import io.max.monumentum.feature.features.cz.CZAscensionSelectorItemOverlayFeature;
import io.max.monumentum.feature.features.chat.ChannelShortcutsFeature;
import io.max.monumentum.feature.features.charmpower.CharmPowerItemOverlayFeature;
import io.max.monumentum.feature.features.chatenhancer.ChatEnhancerFeature;
import io.max.monumentum.feature.features.compass.CompassWaypointFeature;
import io.max.monumentum.feature.features.crimsoncontract.CrimsonContractSwitchReminderFeature;
import io.max.monumentum.feature.features.effects.EffectsHudFeature;
import io.max.monumentum.feature.features.firmament.FirmamentPlacementFeature;
import io.max.monumentum.feature.features.hidehud.HideActionBarFeature;
import io.max.monumentum.feature.features.hidehud.HideHeldItemTooltipFeature;
import io.max.monumentum.feature.features.placeholdercount.PlaceholderCountItemOverlayFeature;
import io.max.monumentum.feature.features.potion.InfinitePotionFeature;
import io.max.monumentum.feature.features.injectors.InjectorsShulkerItemOverlayFeature;
import io.max.monumentum.feature.features.inventorybuttons.InventoryButtonsFeature;
import io.max.monumentum.feature.features.limetesseract.LimeTesseractAnvilCountItemOverlayFeature;
import io.max.monumentum.feature.features.loomfirmament.LoomFirmamentCountItemOverlayFeature;
import io.max.monumentum.feature.features.lootbox.LootboxItemOverlayFeature;
import io.max.monumentum.feature.features.multiload.MultiloadHudFeature;
import io.max.monumentum.feature.features.multitool.MultitoolPredictionFeature;
import io.max.monumentum.feature.features.optigui.OptiguiMonumentaFixFeature;
import io.max.monumentum.feature.features.raritybackdrop.RarityBackdropItemOverlayFeature;
import io.max.monumentum.feature.features.strikechests.StrikeChestsHudFeature;
import io.max.monumentum.feature.features.tablist.MonumentumTablistFeature;
import io.max.monumentum.feature.features.treasurescore.TreasureTreeItemOverlayFeature;
import io.max.monumentum.feature.features.vitals.PlayerVitalsFeature;
import io.max.monumentum.feature.type.ItemOverlayFeature;
import io.max.monumentum.feature.type.TablistFeature;
import io.max.monumentum.hud.HudWidget;
import io.max.monumentum.hud.MonumentumHud;
import java.util.Arrays;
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
          ChannelShortcutsFeature::new,
          ChatEnhancerFeature::new,
          CelestialGemUsedItemOverlayFeature::new,
          CharmPowerItemOverlayFeature::new,
          CompassWaypointFeature::new,
          CrimsonContractSwitchReminderFeature::new,
          CZAscensionSelectorItemOverlayFeature::new,
          EffectsHudFeature::new,
          FirmamentPlacementFeature::new,
          HideActionBarFeature::new,
          HideHeldItemTooltipFeature::new,
          InfinitePotionFeature::new,
          InjectorsShulkerItemOverlayFeature::new,
          InventoryButtonsFeature::new,
          LimeTesseractAnvilCountItemOverlayFeature::new,
          LoomFirmamentCountItemOverlayFeature::new,
          LootboxItemOverlayFeature::new,
          MonumentumTablistFeature::new,
          MultiloadHudFeature::new,
          MultitoolPredictionFeature::new,
          OptiguiMonumentaFixFeature::new,
          PlaceholderCountItemOverlayFeature::new,
          PlayerVitalsFeature::new,
          RarityBackdropItemOverlayFeature::new,
          StrikeChestsHudFeature::new,
          TreasureTreeItemOverlayFeature::new);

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
        List<String> missing =
            Arrays.stream(feature.info().requires())
                .filter(mod -> !FabricLoader.getInstance().isModLoaded(mod))
                .toList();
        if (!missing.isEmpty()) {
          LOGGER.info("Feature {} is off, it needs {}", feature.id(), missing);
          continue;
        }
        if (feature instanceof HudWidget widget) {
          hud.addWidget(widget);
        }
        if (feature instanceof ItemOverlayFeature overlay) {
          ItemOverlayFeature.add(overlay);
        }
        if (feature instanceof TablistFeature tablist) {
          TablistFeature.use(tablist);
        }
        Triggers.bind(feature);
      } catch (RuntimeException | LinkageError e) {
        LOGGER.error("Feature {} can't be started", feature.id(), e);
      }
    }
  }
}
