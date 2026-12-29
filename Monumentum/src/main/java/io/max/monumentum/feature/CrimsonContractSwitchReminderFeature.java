package io.max.monumentum.feature;

import io.max.monumentum.Monumentum;
import io.max.monumentum.config.MonumentumConfig;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Messenger;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.text.Text;

public final class CrimsonContractSwitchReminderFeature extends Feature {
  private boolean wasOverCap;

  public CrimsonContractSwitchReminderFeature() {
    super("crimson_contract_switch_reminder", () -> Monumentum.CONFIG.crimsonContract.enabled);
    onTick(this::check);
    on(Hooks.LEFT_GAME, this::reset);
  }

  private void check(ClientPlayerEntity player) {
    MonumentumConfig.CrimsonContract o = Monumentum.CONFIG.crimsonContract;
    boolean overCap = player.experienceLevel > o.levelCapAfterWhichPlayerGetsReminded;
    if (overCap && !wasOverCap) {
      Messenger.sendClientMessage(
          Text.translatable("monumentum.feature.crimson_contract_switch_reminder.message")
              .withColor(Kaleidoscope.CRIMSON_RED.rgb()));
    }
    wasOverCap = overCap;
  }

  private void reset() {
    wasOverCap = false;
  }
}
