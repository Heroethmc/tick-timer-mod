package ticktimer;

/** Pure tick arithmetic, with no Minecraft classes, so it can be tested on its own. */
public final class Timing {
	public static final int NONE = -1;

	private final int pearlWindow;
	private final int lungeWindow;
	private long now;
	private long pearlAt = NONE;
	private long spearAt = NONE;
	private int slot = NONE;

	private int pearlTicks = NONE;
	private int lungeTicks = NONE;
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
		}
	}

	/** First attack click after swapping to the spear. */
	public void attack() {
		if (spearAt != NONE && now - spearAt <= lungeWindow) {
			lungeTicks = (int) (now - spearAt);
			lungeShownAt = now;
		}
		spearAt = NONE;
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

	public void reset() {
		pearlAt = spearAt = NONE;
		slot = pearlTicks = lungeTicks = NONE;
	}
}
