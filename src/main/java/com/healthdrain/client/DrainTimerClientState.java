package com.healthdrain.client;

import com.healthdrain.network.DrainTimerPayload;

/**
 * Client-side copy of the drain countdown, updated from server packets.
 */
public final class DrainTimerClientState {
	private static int remainingTicks;
	private static boolean active;

	private DrainTimerClientState() {
	}

	public static void update(int remainingTicks, boolean active) {
		DrainTimerClientState.remainingTicks = Math.max(0, remainingTicks);
		DrainTimerClientState.active = active;
	}

	public static void clear() {
		remainingTicks = 0;
		active = false;
	}

	public static boolean isActive() {
		return active;
	}

	public static int getRemainingTicks() {
		return remainingTicks;
	}

	public static String formatCountdown() {
		int totalSeconds = DrainTimerPayload.toSeconds(remainingTicks);
		if (totalSeconds < 0) {
			totalSeconds = 0;
		}
		int minutes = totalSeconds / 60;
		int seconds = totalSeconds % 60;
		return minutes + ":" + String.format("%02d", seconds);
	}
}
