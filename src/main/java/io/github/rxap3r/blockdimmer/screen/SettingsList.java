package io.github.rxap3r.blockdimmer.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;

import org.jspecify.annotations.Nullable;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.config.Setting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** The scrolling list of presets or blocks, each with its slider and switch. */
final class SettingsList extends ContainerObjectSelectionList<SettingsList.Row> {
	private static final int ROW_HEIGHT = 24;
	private static final int GAP = 3;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int GRAY = 0xFF909090;

	SettingsList(Minecraft minecraft, int width) {
		super(minecraft, width, 0, 0, ROW_HEIGHT);
	}

	@Override
	public int getRowWidth() {
		return Math.min(400, width - 24);
	}

	/** Shows other rows and keeps the scroll position. */
	void show(List<Row> rows) {
		double scroll = scrollAmount();
		replaceEntries(rows);
		setScrollAmount(scroll);
	}

	void refresh() {
		children().forEach(Row::refresh);
	}

	void commit() {
		children().forEach(Row::commit);
	}

	abstract static class Row extends ContainerObjectSelectionList.Entry<Row> {
		final List<AbstractWidget> widgets = new ArrayList<>();

		void refresh() {
		}

		void commit() {
		}

		@Override
		public List<? extends GuiEventListener> children() {
			return widgets;
		}

		@Override
		public List<? extends NarratableEntry> narratables() {
			return widgets;
		}
	}

	/** A heading, or a hint in gray. */
	final class TextRow extends Row {
		private final Component text;
		private final boolean heading;

		TextRow(Component text, boolean heading) {
			this.text = text;
			this.heading = heading;
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
			graphics.centeredText(minecraft.font, text, getContentXMiddle(), getContentYMiddle() - 4,
					heading ? WHITE : GRAY);
		}
	}

	/** What a row's button on the right does. */
	record Action(Component label, Runnable run) {
	}

	/** One preset or block: name, slider, reset button, switch, and an optional action. */
	final class SettingRow extends Row {
		private final Component name;
		private final @Nullable Component note;
		private final ItemStack icon;
		private final Setting setting;
		private final DarknessSlider slider;
		private final Button follow;
		private final Button toggle;

		/**
		 * @param inherited     the darkness if the row has none of its own
		 * @param inheritedName translation key of the slider text while it follows, with one argument
		 * @param note          shown when pointing at the name; the name turns yellow
		 */
		SettingRow(Component name, ItemStack icon, Setting setting, IntSupplier inherited, String inheritedName,
				@Nullable Component note, @Nullable Action action) {
			this.name = name;
			this.note = note;
			this.icon = icon;
			this.setting = setting;
			slider = new DarknessSlider(116, () -> setting.darknessOr(inherited.getAsInt()),
					percent -> setting.darkness() == null
							? Component.translatable(inheritedName, percent)
							: Component.translatable("block-dimmer.percent", percent),
					percent -> {
						setting.setDarkness(percent);
						SettingsList.this.refresh();
					});
			follow = Button.builder(Component.translatable("block-dimmer.reset"), _ -> {
				setting.setDarkness(null);
				changed();
			}).width(36).tooltip(Tooltip.create(Component.translatable("block-dimmer.follow." + inheritedName
					.substring(inheritedName.lastIndexOf('.') + 1)))).build();
			toggle = Button.builder(CommonComponents.EMPTY, _ -> {
				setting.setEnabled(!setting.enabled());
				changed();
			}).width(32).build();
			widgets.addAll(List.of(slider, follow, toggle));

			if (action != null) {
				widgets.add(Button.builder(action.label(), _ -> action.run().run()).width(50).build());
			}

			refresh();
		}

		private void changed() {
			BlockDimmer.commit();
			SettingsList.this.refresh();
		}

		@Override
		void refresh() {
			slider.refresh();
			follow.active = setting.darkness() != null;
			toggle.setMessage(setting.enabled() ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
		}

		@Override
		void commit() {
			slider.commit();
		}

		@Override
		public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
			int x = getContentRight();

			for (AbstractWidget widget : widgets.reversed()) {
				x -= widget.getWidth();
				widget.setPosition(x, getContentY());
				widget.extractRenderState(graphics, mouseX, mouseY, a);
				x -= GAP;
			}

			int left = getContentX();

			if (!icon.isEmpty()) {
				graphics.item(icon, left, getContentY() + 2);
				left += 20;
			}

			String text = name.getString();
			int space = x - left;

			if (minecraft.font.width(text) > space) {
				text = minecraft.font.plainSubstrByWidth(text, space - minecraft.font.width("…")) + "…";
			}

			graphics.text(minecraft.font, text, left, getContentYMiddle() - 4,
					!setting.enabled() ? GRAY : note != null ? 0xFFFFFF55 : WHITE);

			if (hovered && mouseX < x) {
				graphics.setTooltipForNextFrame(note != null ? note : name, mouseX, mouseY);
			}
		}
	}
}
