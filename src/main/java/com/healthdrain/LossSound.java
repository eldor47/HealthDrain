package com.healthdrain;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Sounds that can play when max health is reduced.
 */
public enum LossSound {
	OFF("Off", null),
	HURT("Player Hurt", SoundEvents.PLAYER_HURT),
	ANVIL("Anvil", SoundEvents.ANVIL_LAND),
	TOTEM("Totem", SoundEvents.TOTEM_USE);

	private final String label;
	private final SoundEvent sound;

	LossSound(String label, SoundEvent sound) {
		this.label = label;
		this.sound = sound;
	}

	public String label() {
		return label;
	}

	public SoundEvent sound() {
		return sound;
	}
}
