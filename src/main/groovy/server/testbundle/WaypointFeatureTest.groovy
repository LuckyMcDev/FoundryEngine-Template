package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import de.luckymcdev.foundryengine.waypoint.common.Waypoint

class WaypointFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("waypoint data serialization") {
			def waypoint = new Waypoint("Smoke Test", "T", 10, 64, -20, Color.CYAN)
			def restored = Waypoint.fromNbt(waypoint.toNbt())
			assert restored.name() == waypoint.name()
			assert restored.icon() == waypoint.icon()
			assert restored.x() == waypoint.x()
			assert restored.y() == waypoint.y()
			assert restored.z() == waypoint.z()
			assert restored.color().argb() == waypoint.color().argb()
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("waypoints")
	}
}
