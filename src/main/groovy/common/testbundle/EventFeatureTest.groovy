package common.testbundle

import de.luckymcdev.foundryengine.event.common.BundleEvents
import de.luckymcdev.foundryengine.event.common.PlayerEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class EventFeatureTest implements BundleEntrypoint {
	private static boolean observedPlayerTick
	private static boolean observedVanillaEvent

	@Override
	void onLoad() {
		PlayerEvents.tick {
			if (!observedPlayerTick) {
				observedPlayerTick = true
				TB.log("[TestBundle] PASS: player tick callback dispatched", [] as Object[])
			}
		}
		BundleEvents.vanillaGame {
			if (!observedVanillaEvent) {
				observedVanillaEvent = true
				TB.log("[TestBundle] PASS: vanilla game event callback dispatched", [] as Object[])
			}
		}

		TB.check("player and vanilla event subscriptions") {
			assert PlayerEvents.TICK != null
			assert BundleEvents.VANILLA_GAME != null
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("event subscriptions")
	}
}
