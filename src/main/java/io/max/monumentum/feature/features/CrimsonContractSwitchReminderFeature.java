package io.max.monumentum.feature.features;

import io.max.monumentum.config.options.CrimsonContractSwitchReminderOptions;
import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import io.max.monumentum.util.Kaleidoscope;
import io.max.monumentum.util.Messenger;
import net.minecraft.text.Text;

@FeatureInfo(
    id = "crimson_contract_switch_reminder",
    options = CrimsonContractSwitchReminderOptions.class)
public final class CrimsonContractSwitchReminderFeature extends Feature {

  @Override
  protected void hook() {
    whenBecomesTrue(
        "level check",
        player -> {
          CrimsonContractSwitchReminderOptions o = options();
          return player.experienceLevel > o.levelCapAfterWhichPlayerGetsReminded;
        },
        () ->
            Messenger.sendClientMessage(
                Text.translatable("monumentum.feature.crimson_contract_switch_reminder.message")
                    .styled(
                        style -> style.withColor(Kaleidoscope.CRIMSON_RED.rgb()).withBold(true))));
  }
}
