package ticktimer;

/** Pure tick arithmetic, with no Minecraft classes, so it can be tested on its own. */
public final class Timing {
	public static final int NONE = -1;

	private final int pearlWindow;
	private final int lungeWindow;
	private long now;
	private long pearlAt = NONE;
	private long spearAt = NONE;
	private long clickAt = NONE;
	private int slot = NONE;

	private int pearlTicks = NONE;
	private int lungeTicks = NONE;
	private boolean lungeMissed;
	private long pearlShownAt;
	private long lungeShownAt;

	public Timing(int pearlWindow, int lungeWindow) {
		this.pearlWindow = pearlWindow;
		this.lungeWindow = lungeWindow;
	}

	public void tick() {
		now++;
	}

	/** Call often with the selected slot; only a change of slot starts or cancels the lunge timer. */
	public void slot(int selected, boolean isLungeSpear) {
		if (selected != slot) {
			boolean first = slot == NONE;
			slot = selected;
			spearAt = isLungeSpear && !first ? now : NONE;
			clickAt = NONE;
		}
	}

	/** An attack click. The first one after swapping counts as a miss unless {@link #lunge()} follows. */
	public void attack() {
		if (!lungePending()) {
			spearAt = NONE;
			return;
		}
		if (clickAt == NONE) {
			lungeTicks = (int) (now - spearAt);
			lungeMissed = true;
			lungeShownAt = now;
		}
		clickAt = now;
	}

	/** The game accepted a spear attack, so the player lunges now. */
	public void lunge() {
		if (lungePending()) {
			lungeTicks = (int) (now - spearAt);
			lungeMissed = false;
			lungeShownAt = now;
		}
		spearAt = NONE;
	}

	/** The window restarts on every click, so spamming until the spear is charged stays one attempt. */
	private boolean lungePending() {
		return spearAt != NONE && now - (clickAt == NONE ? spearAt : clickAt) <= lungeWindow;
	}

	public void pearl() {
		pearlAt = now;
	}

	/** First wind charge after the pearl. */
	public void windCharge() {
		if (pearlAt != NONE && now - pearlAt <= pearlWindow) {
			pearlTicks = (int) (now - pearlAt);
			pearlShownAt = now;
		}
		pearlAt = NONE;
	}

	/** Result to draw, or NONE once it is older than showFor ticks (0 = keep forever). */
	public int pearlResult(int showFor) {
		return showFor > 0 && now - pearlShownAt > showFor ? NONE : pearlTicks;
	}

	public int lungeResult(int showFor) {
		return showFor > 0 && now - lungeShownAt > showFor ? NONE : lungeTicks;
	}

	/** True if the lunge result is a click that did not lunge. */
	public boolean lungeMissed() {
		return lungeMissed;
	}

	public void reset() {
		pearlAt = spearAt = clickAt = NONE;
		slot = pearlTicks = lungeTicks = NONE;
	}
}
