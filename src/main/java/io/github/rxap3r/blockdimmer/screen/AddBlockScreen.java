package io.github.rxap3r.blockdimmer.screen;

import java.util.ArrayList;
import java.util.List;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.BlockLookup;
import io.github.rxap3r.blockdimmer.config.BlockIds;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Adds a block by its ID, with suggestions while typing. */
final class AddBlockScreen extends Screen {
	private static final int WIDTH = 260;
	private static final int GREEN = 0xFF55FF55;
	private static final int RED = 0xFFFF5555;

	private final Screen parent;
	private final List<String> ids = BlockLookup.searchableIds();
	private final List<Button> suggestionButtons = new ArrayList<>();
	private List<String> suggestions = List.of();
	private EditBox input;
	private Component message = CommonComponents.EMPTY;
	private int messageColor = GREEN;

	AddBlockScreen(Screen parent) {
		super(Component.translatable("block-dimmer.add.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int left = (width - WIDTH) / 2;
		String typed = input == null ? "" : input.getValue();
		input = addRenderableWidget(new EditBox(font, left, 28, WIDTH - 54, 20, title));
		input.setMaxLength(200);
		input.setHint(Component.translatable("block-dimmer.add.hint"));
		addRenderableWidget(Button.builder(Component.translatable("block-dimmer.add.button"),
				_ -> add(input.getValue())).bounds(left + WIDTH - 50, 28, 50, 20).build());

		suggestionButtons.clear();

		for (int y = 68; y + 20 <= height - 34; y += 21) {
			int index = suggestionButtons.size();
			suggestionButtons.add(addRenderableWidget(Button.builder(CommonComponents.EMPTY,
					_ -> add(suggestions.get(index))).bounds(left, y, WIDTH, 20).build()));
		}

		addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, _ -> onClose())
				.bounds(width / 2 - 60, height - 27, 120, 20).build());
		input.setValue(typed);
		showSuggestions(typed);
		input.setResponder(text -> {
			message = CommonComponents.EMPTY;
			showSuggestions(text);
		});
		setInitialFocus(input);
	}

	@Override
	protected void repositionElements() {
		rebuildWidgets();
	}

	private void showSuggestions(String text) {
		suggestions = BlockIds.suggest(text, ids, suggestionButtons.size());

		for (int i = 0; i < suggestionButtons.size(); i++) {
			Button button = suggestionButtons.get(i);
			button.visible = i < suggestions.size();

			if (button.visible) {
				button.setMessage(Component.literal(suggestions.get(i)));
			}
		}
	}

	private void add(String id) {
		BlockDimmer.AddResult result = BlockDimmer.add(id);

		if (result.added()) {
			input.setValue("");
		}

		message = result.message();
		messageColor = result.added() ? GREEN : RED;
		setFocused(input);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (event.isConfirmation() && getFocused() == input) {
			add(input.getValue());
			return true;
		}

		return super.keyPressed(event);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(font, title, width / 2, 12, 0xFFFFFFFF);
		graphics.centeredText(font, message, width / 2, 54, messageColor);
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
