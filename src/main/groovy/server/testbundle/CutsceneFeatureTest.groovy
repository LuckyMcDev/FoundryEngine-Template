package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.cutscene.common.model.Cutscene
import de.luckymcdev.foundryengine.easing.common.BezierPath
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3

class CutsceneFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("cutscene path, endpoint rotation, and serialization") {
			def start = new Vec3(4, 70, -3)
			def cutscene = new Cutscene("smoke_test",
					new Vec2(0, 0), new Vec2(10, 90), new BezierPath(start))
			cutscene.setDefaultLength(40)
			cutscene.setDefaultEasing("SINE_IN_OUT")

			assert cutscene.getAnchorPointCount() == 1
			assert cutscene.getDefaultLength() == 40
			assert cutscene.getPosAt(0).distanceTo(start) < 0.001d
			def restored = Cutscene.fromNbt(cutscene.toNbt())
			assert restored.getName() == "smoke_test"
			assert restored.getAnchorPointCount() == 1
			assert restored.getDefaultEasing() == "SINE_IN_OUT"
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("cutscenes")
	}
}
