package io.github.rxap3r.blockdimmer.screen;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import io.github.rxap3r.blockdimmer.BlockDimmer;
import io.github.rxap3r.blockdimmer.config.Preset;
import io.github.rxap3r.blockdimmer.config.Presets;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** SkyBlock areas, general presets and the player's own blocks. */
public final class MainScreen extends ListScreen {
	static final String FOLLOWS_GLOBAL = "block-dimmer.follows.global";

	public MainScreen(@Nullable Screen parent) {
		super(parent, Component.translatable("block-dimmer.title"));
	}

	@Override
	Component switchName() {
		return Component.translatable("block-dimmer.enabled");
	}

	@Override
	boolean enabled() {
		return config.enabled();
	}

	@Override
	void setEnabled(boolean enabled) {
		config.setEnabled(enabled);
	}

	@Override
	DarknessSlider createSlider() {
		DarknessSlider slider = new DarknessSlider(190, config::globalDarkness,
				percent -> Component.translatable("block-dimmer.global", percent), percent -> {
			config.setGlobalDarkness(percent);
			list.refresh();
		});
		slider.setTooltip(Tooltip.create(Component.translatable("block-dimmer.global.tooltip")));
		return slider;
	}

	@Override
	List<SettingsList.Row> rows() {
		List<SettingsList.Row> rows = new ArrayList<>();
		rows.add(list.new TextRow(Component.translatable("block-dimmer.section.areas"), true));
		Presets.ALL.stream().filter(Preset::area).map(this::presetRow).forEach(rows::add);
		rows.add(list.new TextRow(Component.translatable("block-dimmer.section.general"), true));
		Presets.ALL.stream().filter(preset -> !preset.area()).map(this::presetRow).forEach(rows::add);
		rows.add(list.new TextRow(Component.translatable("block-dimmer.section.own"), true));

		if (config.blocks().isEmpty()) {
			rows.add(list.new TextRow(Component.translatable("block-dimmer.own.empty"), false));
		}

		config.blocks().forEach((id, setting) -> rows.add(list.new SettingRow(name(id), icon(id), setting,
				config::globalDarkness, FOLLOWS_GLOBAL, null,
				new SettingsList.Action(Component.translatable("block-dimmer.remove"), () -> {
					config.blocks().remove(id);
					BlockDimmer.commit();
					showRows();
				}))));
		return rows;
	}

	private SettingsList.Row presetRow(Preset preset) {
		return list.new SettingRow(Component.translatable(preset.translationKey()), icon(preset.blocks().getFirst()),
				config.preset(preset.id()), config::globalDarkness, FOLLOWS_GLOBAL, null,
				new SettingsList.Action(Component.translatable("block-dimmer.blocks"),
						() -> minecraft.gui.setScreen(new PresetScreen(this, preset))));
	}

	@Override
	List<Button> footerButtons() {
		return List.of(Button.builder(Component.translatable("block-dimmer.add"),
				_ -> minecraft.gui.setScreen(new AddBlockScreen(this))).width(120).build());
	}
}
