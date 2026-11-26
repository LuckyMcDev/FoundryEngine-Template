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
				de.luckymcdev.foundryengine.Common.LOGGER.info(
						"[TestBundle] PASS: player tick callback dispatched")
			}
		}
		BundleEvents.vanillaGame {
			if (!observedVanillaEvent) {
				observedVanillaEvent = true
				de.luckymcdev.foundryengine.Common.LOGGER.info(
						"[TestBundle] PASS: vanilla game event callback dispatched")
			}
		}

		FeatureTestSupport.check("player and vanilla event subscriptions") {
			assert PlayerEvents.TICK != null
			assert BundleEvents.VANILLA_GAME != null
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("event subscriptions")
	}
}
