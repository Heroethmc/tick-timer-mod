package ticktimer;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** config/ticktimer.properties, created on first launch. Restart the game after editing. */
public final class Config {
	private static final String DEFAULTS = """
			# Distance of the lower line from the bottom of the screen
			offset_from_bottom=86
			# Move left (negative) or right (positive) from the centre
			offset_x=0
			# How long a result stays on screen, in ticks (20 = 1 second, 0 = forever)
			show_for_ticks=60
			# Largest gap that still counts as an attempt
			pearl_window_ticks=40
			lunge_window_ticks=20
			# Lunge swap colours: green up to this many ticks, yellow up to the next, then red
			lunge_green_ticks=0
			lunge_yellow_ticks=1
			""";

	private final Properties values = new Properties();
	private final Properties defaults = new Properties();

	public Config(Path file) {
		try {
			defaults.load(new java.io.StringReader(DEFAULTS));
			if (Files.notExists(file)) {
				Files.createDirectories(file.getParent());
				Files.writeString(file, DEFAULTS);
			}
			try (Reader reader = Files.newBufferedReader(file)) {
				values.load(reader);
			}
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("[Tick Timer] Could not read config, using defaults: " + e);
		}
	}

	public int get(String key) {
		int fallback = Integer.parseInt(defaults.getProperty(key));
		try {
			return Integer.parseInt(values.getProperty(key, "").trim());
		} catch (NumberFormatException e) {
			return fallback;
		}
	}
}
