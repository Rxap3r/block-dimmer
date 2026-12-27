package io.github.rxap3r.blockdimmer.screen;

import java.util.ArrayList;
import java.util.List;

import io.github.rxap3r.blockdimmer.config.Preset;
import io.github.rxap3r.blockdimmer.config.PresetSetting;
import io.github.rxap3r.blockdimmer.config.Setting;

import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** The blocks of one preset. */
final class PresetScreen extends ListScreen {
	private final Preset preset;
	private final PresetSetting setting;

	PresetScreen(Screen parent, Preset preset) {
		super(parent, Component.translatable(preset.translationKey()));
		this.preset = preset;
		this.setting = config.preset(preset.id());
	}

	@Override
	Component switchName() {
		return Component.translatable("block-dimmer.preset_enabled");
	}

	@Override
	boolean enabled() {
		return setting.enabled();
	}

	@Override
	void setEnabled(boolean enabled) {
		setting.setEnabled(enabled);
	}

	private int presetDarkness() {
		return setting.darknessOr(config.globalDarkness());
	}

	@Override
	DarknessSlider createSlider() {
		DarknessSlider slider = new DarknessSlider(190, this::presetDarkness,
				percent -> Component.translatable("block-dimmer.preset_darkness", percent), percent -> {
			setting.setDarkness(percent);
			list.refresh();
		});
		slider.setTooltip(Tooltip.create(Component.translatable("block-dimmer.preset_darkness.tooltip")));
		return slider;
	}

	@Override
	List<SettingsList.Row> rows() {
		List<SettingsList.Row> rows = new ArrayList<>();

		for (String id : preset.blocks()) {
			Setting own = config.blocks().get(id);
			Component note = own != null && own.enabled() ? Component.translatable("block-dimmer.overridden") : null;
			rows.add(list.new SettingRow(name(id), icon(id), setting.block(id), this::presetDarkness,
					"block-dimmer.follows.preset", note, null));
		}

		return rows;
	}
}
