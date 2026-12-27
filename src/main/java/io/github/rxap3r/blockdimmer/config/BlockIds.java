package io.github.rxap3r.blockdimmer.config;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;

/** Checks and searches block IDs typed by the player. */
public final class BlockIds {
	private static final Pattern VALID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9_./-]+");

	private BlockIds() {
	}

	public enum Problem {
		EMPTY, MALFORMED, UNKNOWN;

		public String translationKey() {
			return "block-dimmer.error." + name().toLowerCase(Locale.ROOT);
		}
	}

	/** The full ID, and what is wrong with it, or null if it can be used. */
	public record Result(String id, @Nullable Problem problem) {
	}

	/** Trims, lowercases, and adds {@code minecraft:} if there is no namespace. */
	public static String normalize(String input) {
		String id = input.strip().toLowerCase(Locale.ROOT).replace(' ', '_');
		return id.isEmpty() || id.contains(":") ? id : "minecraft:" + id;
	}

	public static Result check(String input, Predicate<String> exists) {
		String id = normalize(input);
		Problem problem = null;

		if (id.isEmpty()) {
			problem = Problem.EMPTY;
		} else if (!VALID.matcher(id).matches()) {
			problem = Problem.MALFORMED;
		} else if (!exists.test(id)) {
			problem = Problem.UNKNOWN;
		}

		return new Result(id, problem);
	}

	/** IDs that contain the typed text. Names that start with it come first, then shorter ones. */
	public static List<String> suggest(String input, Collection<String> ids, int limit) {
		String query = input.strip().toLowerCase(Locale.ROOT).replace(' ', '_');

		if (query.isEmpty()) {
			return List.of();
		}

		return ids.stream()
				.filter(id -> id.contains(query))
				.sorted(Comparator.comparing((String id) -> !id.startsWith(query) && !name(id).startsWith(query))
						.thenComparing(String::length)
						.thenComparing(Comparator.naturalOrder()))
				.limit(limit)
				.toList();
	}

	private static String name(String id) {
		return id.substring(id.indexOf(':') + 1);
	}
}
