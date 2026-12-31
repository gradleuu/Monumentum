package io.max.monumentum.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;

public final class ItemsConfig extends ConfigSection {
  public boolean rarityBackdrop = true;
  public boolean charmPower = true;
  public boolean fishTier = true;
  public boolean celestialGemUsed = true;
  public boolean treasureTree = true;
  public boolean zenithAscension = true;
  public boolean bookOfSouls = true;
  public boolean lootbox = true;
  public boolean injectorCount = true;
  public boolean loomFirmamentCount = true;
  public boolean quiverCount = true;
  public boolean tesseractAnvilCount = true;
  public boolean tesseractSpecialization = true;
  public boolean placeholderCount = true;
  public boolean itemCooldown = true;

  public ExcavatorConfig excavator = new ExcavatorConfig();
  public MultiloadConfig multiload = new MultiloadConfig();
  public MultitoolConfig multitool = new MultitoolConfig();
}
