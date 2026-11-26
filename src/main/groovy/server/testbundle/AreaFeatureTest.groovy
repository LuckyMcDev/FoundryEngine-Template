package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.area.AreaMod
import de.luckymcdev.foundryengine.area.common.AABBArea
import de.luckymcdev.foundryengine.area.common.BlockArea
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import net.minecraft.core.BlockPos
import net.minecraft.world.level.Level
import net.minecraft.world.phys.Vec3

class AreaFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("AABB and block area bounds") {
			def box = AABBArea.of(FeatureTestSupport.id("bounds_test"),
					new Vec3(-2, 60, -2), new Vec3(2, 70, 2), Level.OVERWORLD, Color.ORANGE)
			assert box.contains(new Vec3(0, 64, 0))
			assert !box.contains(new Vec3(3, 64, 0))

			def block = BlockArea.of(FeatureTestSupport.id("block_bounds_test"),
					new BlockPos(5, 65, 5), Level.OVERWORLD, Color.LIME)
			assert block.contains(new BlockPos(5, 65, 5))
			assert !block.contains(new BlockPos(5, 66, 5))
		}

		if (!AreaMod.isEnabled()) {
			FeatureTestSupport.skip("area manager registration and removal", "area module is disabled")
		} else {
			FeatureTestSupport.check("area manager registration and removal") {
				def manager = Common.getAreaManager()
				assert manager != null
				def area = AABBArea.of(FeatureTestSupport.id("manager_test"),
						new Vec3(0, 60, 0), new Vec3(1, 61, 1), Level.OVERWORLD, Color.CYAN)
				manager.register(null, area)
				assert manager.getArea(area.id()) == area
				manager.remove(null, area)
				assert manager.getArea(area.id()) == null
			}
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("spatial areas")
	}
}
