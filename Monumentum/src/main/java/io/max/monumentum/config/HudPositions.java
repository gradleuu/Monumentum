package io.max.monumentum.config;

import io.max.monumentum.Monumentum;
import io.max.monumentum.hud.HudPosition;
import java.util.function.Supplier;
import me.fzzyhmstrs.fzzy_config.api.ConfigApi;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.minecraft.util.Identifier;

public final class HudPositions extends Config {
  public Placement effectsHud = new Placement(0f, 0.45f, 2, 0);
  public Placement multiload = new Placement(0.5f, 0.05f, 0, 0);
  public Placement contentTracker = new Placement(0.5f, 0.05f, 0, 18);
  public Placement poiStopwatch = new Placement(0f, 0.25f, 2, 0);

  public HudPositions() {
    super(new Identifier(Monumentum.MOD_ID, "hud"), "", "", "monumentum-hud");
  }

  public static HudPositions load() {
    Supplier<HudPositions> defaults = HudPositions::new;
    return ConfigApi.readOrCreateAndValidate(defaults);
  }

  public static final class Placement extends ConfigSection {
    public ValidatedFloat anchorX;
    public ValidatedFloat anchorY;
    public ValidatedInt offsetX;
    public ValidatedInt offsetY;

    private Placement(float anchorX, float anchorY, int offsetX, int offsetY) {
      this.anchorX = new ValidatedFloat(anchorX, 1f, 0f);
      this.anchorY = new ValidatedFloat(anchorY, 1f, 0f);
      this.offsetX = new ValidatedInt(offsetX, 1000, -1000);
      this.offsetY = new ValidatedInt(offsetY, 1000, -1000);
    }

    public HudPosition get() {
      return new HudPosition(anchorX.get(), anchorY.get(), offsetX.get(), offsetY.get());
    }

    public void set(HudPosition position) {
      anchorX.validateAndSet(position.anchorX());
      anchorY.validateAndSet(position.anchorY());
      offsetX.validateAndSet(position.offsetX());
      offsetY.validateAndSet(position.offsetY());
    }
  }
}
