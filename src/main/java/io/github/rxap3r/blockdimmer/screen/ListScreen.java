package io.github.rxap3r.blockdimmer.screen;

import java.util.List;

import org.jspecify.annotations.Nullable;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.BlockLookup;
import io.github.rxap3r.blockdimmer.config.DimConfig;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** A title, a switch and a slider above a list of settings. */
abstract class ListScreen extends Screen {
	final DimConfig config = BlockDimmer.config();
	private final @Nullable Screen parent;
	private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this, 56, 33);
	SettingsList list;
	private DarknessSlider slider;
	private Button toggle;

	ListScreen(@Nullable Screen parent, Component title) {
		super(title);
		this.parent = parent;
	}

	/** What the switch at the top turns on and off. */
	abstract Component switchName();

	abstract boolean enabled();

	abstract void setEnabled(boolean enabled);

	abstract DarknessSlider createSlider();

	abstract List<SettingsList.Row> rows();

	/** Buttons to the left of "Done". */
	List<Button> footerButtons() {
		return List.of();
	}

	@Override
	protected void init() {
		LinearLayout header = layout.addToHeader(LinearLayout.vertical().spacing(6));
		header.defaultCellSetting().alignHorizontallyCenter();
		header.addChild(new StringWidget(title, font));
		LinearLayout controls = header.addChild(LinearLayout.horizontal().spacing(4));
		toggle = controls.addChild(Button.builder(CommonComponents.EMPTY, _ -> {
			setEnabled(!enabled());
			BlockDimmer.commit();
			refresh();
		}).width(110).build());
		slider = controls.addChild(createSlider());
		list = layout.addToContents(new SettingsList(minecraft, width));
		LinearLayout footer = layout.addToFooter(LinearLayout.horizontal().spacing(8));
		footerButtons().forEach(footer::addChild);
		footer.addChild(Button.builder(CommonComponents.GUI_DONE, _ -> onClose()).width(120).build());
		layout.visitWidgets(this::addRenderableWidget);
		repositionElements();
	}

	/** Runs on opening, on resizing, and when coming back from another screen. */
	@Override
	protected void repositionElements() {
		layout.arrangeElements();
		list.updateSize(width, layout);
		showRows();
	}

	void showRows() {
		list.show(rows());
		refresh();
	}

	void refresh() {
		toggle.setMessage(CommonComponents.optionStatus(switchName(), enabled()));
		slider.refresh();
		list.refresh();
	}

	static ItemStack icon(String id) {
		return BlockLookup.find(id).map(block -> new ItemStack(block.asItem())).orElse(ItemStack.EMPTY);
	}

	/** The block's name, or its ID if the mod it belongs to is missing. */
	static Component name(String id) {
		return BlockLookup.find(id).<Component>map(block -> block.getName()).orElseGet(() -> Component.literal(id));
	}

	@Override
	public void removed() {
		slider.commit();
		list.commit();
	}

	@Override
	public void onClose() {
		minecraft.gui.setScreen(parent);
	}
}
