package io.max.monumentum.feature.features.tablist;

import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public record TablistEntry(Text displayName, @Nullable Identifier skin) {}
