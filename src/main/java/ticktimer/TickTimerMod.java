package ticktimer;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;

/** Watches your own inputs and draws the result. It never presses, delays or cancels anything. */
public final class TickTimerMod implements ClientModInitializer {
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GOLD = 0xFFFFAA00;
	private static final int GREEN = 0xFF55FF55;
	private static final int YELLOW = 0xFFFFFF55;
	private static final int RED = 0xFFFF5555;

	private static Timing timing;

	private Config config;
	private boolean visible = true;

	@Override
	public void onInitializeClient() {
		config = new Config(FabricLoader.getInstance().getConfigDir().resolve("ticktimer.properties"));
		timing = new Timing(config.get("pearl_window_ticks"), config.get("lunge_window_ticks"));

		KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.ticktimer.toggle",
				InputConstants.UNKNOWN.getValue(),
				KeyMapping.Category.register(Identifier.fromNamespaceAndPath("ticktimer", "main"))));

		// Scroll wheel swaps happen between ticks, number keys during one: look at both ends of the tick.
		ClientTickEvents.START_CLIENT_TICK.register(client -> {
			timing.tick();
			watchSlot(client.player);
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			watchSlot(client.player);
			while (toggle.consumeClick()) {
				visible = !visible;
			}
		});

		// Runs after the number keys were handled and before the attack. A held button has 0 clicks.
		ClientPreAttackCallback.EVENT.register((client, player, clickCount) -> {
			watchSlot(player);
			if (clickCount > 0) {
				timing.attack();
			}
			return false;
		});

		UseItemCallback.EVENT.register((player, level, hand) -> {
			if (level.isClientSide()) {
				ItemStack stack = player.getItemInHand(hand);
				if (!player.getCooldowns().isOnCooldown(stack)) {
					if (stack.is(Items.ENDER_PEARL)) {
						timing.pearl();
					} else if (stack.is(Items.WIND_CHARGE)) {
						timing.windCharge();
					}
				}
			}
			return InteractionResult.PASS;
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("ticktimer", "overlay"), (graphics, delta) -> draw(graphics));
	}

	/** Called by the mixin when the game accepts a spear attack. */
	public static void onSpearAttack() {
		Player player = Minecraft.getInstance().player;
		if (timing != null && player != null && canLunge(player)) {
			timing.lunge();
		}
	}

	/** The game's own conditions for Lunge; without them the spear only jabs. */
	private static boolean canLunge(Player player) {
		return (player.getFoodData().hasEnoughFood() || player.getAbilities().mayfly)
				&& !player.isPassenger() && !player.isFallFlying() && !player.isInWater();
	}

	private void watchSlot(Player player) {
		if (player == null) {
			timing.reset();
		} else {
			timing.slot(player.getInventory().getSelectedSlot(), isLungeSpear(player.getMainHandItem()));
		}
	}

	private static boolean isLungeSpear(ItemStack stack) {
		return stack.has(DataComponents.PIERCING_WEAPON)
				&& stack.getEnchantments().keySet().stream().anyMatch(enchantment -> enchantment.is(Enchantments.LUNGE));
	}

	private void draw(GuiGraphics graphics) {
		Minecraft client = Minecraft.getInstance();
		if (!visible || client.options.hideGui) {
			return;
		}

		int showFor = config.get("show_for_ticks");
		int y = graphics.guiHeight() - config.get("offset_from_bottom");
		int pearl = timing.pearlResult(showFor);
		int lunge = timing.lungeResult(showFor);

		if (pearl != Timing.NONE) {
			line(graphics, client.font, "Pearl Catch: ", pearl, "", GOLD, y - 10);
		}
		if (lunge != Timing.NONE) {
			boolean missed = timing.lungeMissed();
			int color = missed ? RED : lunge <= config.get("lunge_green_ticks") ? GREEN : lunge <= config.get("lunge_yellow_ticks") ? YELLOW : RED;
			line(graphics, client.font, "Lunge Swap: ", lunge, missed ? " (no lunge)" : "", color, y);
		}
	}

	private void line(GuiGraphics graphics, Font font, String label, int ticks, String suffix, int color, int y) {
		String value = ticks + (ticks == 1 ? " tick" : " ticks") + suffix;
		int x = (graphics.guiWidth() - font.width(label + value)) / 2 + config.get("offset_x");
		graphics.drawString(font, label, x, y, WHITE);
		graphics.drawString(font, value, x + font.width(label), y, color);
	}
}
