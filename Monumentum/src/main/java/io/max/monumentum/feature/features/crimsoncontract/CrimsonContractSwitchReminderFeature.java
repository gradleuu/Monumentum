package io.max.monumentum.feature.features.crimsoncontract;

import static io.max.monumentum.feature.Trigger.LEFT_GAME;
import static io.max.monumentum.feature.Trigger.TICK;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.feature.On;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Messenger;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

@FeatureInfo(id = "crimson_contract_switch_reminder")
public final class CrimsonContractSwitchReminderFeature extends Feature {
  private boolean wasOverCap;

  @On(TICK)
  private void check(ClientPlayerEntity player) {
    MonumentumConfig.CrimsonContract o = Monumentum.CONFIG.crimsonContract;
    boolean overCap = player.experienceLevel > o.levelCapAfterWhichPlayerGetsReminded;
    if (overCap && !wasOverCap) {
      Messenger.sendClientMessage(
          Text.translatable("monumentum.feature.crimson_contract_switch_reminder.message")
              .styled(style -> style.withColor(Kaleidoscope.CRIMSON_RED.rgb()).withBold(true)));
    }
    wasOverCap = overCap;
  }

  @On(LEFT_GAME)
  private void reset() {
    wasOverCap = false;
  }
}
