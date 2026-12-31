package io.max.monumentum.api.shard;

import java.util.Locale;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The name of a server the player can be on, like {@code ring-2} or {@code ring-eu-11}.
 *
 * @param name the shard's name without the rest, like {@code ring}
 * @param region where the server is, like {@code eu}, or {@link #NO_REGION}
 * @param instance the shard's number, or {@link #NO_INSTANCE}
 */
public record ShardId(String name, String region, int instance) {

	/** Used for {@link #region()} when the shard's name doesn't have one. */
	public static final String NO_REGION = "";

	/** Used for {@link #instance()} when there is no shard number. */
	public static final int NO_INSTANCE = -1;

	/** Used instead of {@code null}. */
	public static final ShardId UNKNOWN = new ShardId("unknown", NO_INSTANCE);

	private static final Pattern PATTERN =
			Pattern.compile("^(.+?)(?:-([a-z]{2,3}))?(?:-(\\d+))?$", Pattern.CASE_INSENSITIVE);

	public ShardId {
		Objects.requireNonNull(name, "name");
		Objects.requireNonNull(region, "region");
	}

	/** A shard without a region. */
	public ShardId(String name, int instance) {
		this(name, NO_REGION, instance);
	}

	public static ShardId parse(String raw) {
		Matcher m = PATTERN.matcher(raw);
		if (!m.matches()) {
			return new ShardId(raw, NO_INSTANCE);
		}
		String region = m.group(2) == null ? NO_REGION : m.group(2).toLowerCase(Locale.ROOT);
		if (m.group(3) == null) {
			return new ShardId(m.group(1), region, NO_INSTANCE);
		}
		try {
			return new ShardId(m.group(1), region, Integer.parseInt(m.group(3)));
		} catch (NumberFormatException ignored) {
			// digits overflow int: whole string is the name
			return new ShardId(raw, NO_INSTANCE);
		}
	}

	/**
	 * @return {@code true} if the shard had a region.
	 */
	public boolean hasRegion() {
		return !region.isEmpty();
	}

	/**
	 * @return {@code true} if the shard had a number.
	 */
	public boolean hasInstance() {
		return instance != NO_INSTANCE;
	}
}
