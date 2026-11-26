package client.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.builder.common.particle.ParticleBuilder
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color

class ParticleFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		def particle = ParticleBuilder.create(FeatureTestSupport.id("smoke_test_particle"))
				.lifetime(40)
				.color(Color.CYAN)
				.scale(0.5f)

		FeatureTestSupport.check("particle builder keyframes and lifetime") {
			assert particle.getId() == FeatureTestSupport.id("smoke_test_particle")
			assert particle.getLifetime() == 40
			assert particle.getColorData() != null
			assert particle.getScaleData() != null
			assert particle.mergedData().size() == 2
			assert particle.build() != null
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("particles")
	}
}
