package io.max.monumentum.feature.features.chatenhancer;

import io.max.monumentum.feature.Feature;
import io.max.monumentum.feature.FeatureInfo;
import net.minecraft.text.Text;

@FeatureInfo(id = "chat_enhancer")
public final class ChatEnhancerFeature extends Feature {
  private static volatile ChatEnhancerFeature instance;

  @Override
  protected void hook() {
    instance = this;
  }

  public static Text enhance(Text message) {
    ChatEnhancerFeature feature = instance;
    if (feature == null) {
      return message;
    }
    return feature.getOrDisableFeature(
        "enhance", message, () -> ChatTransformer.transform(message));
  }
}
