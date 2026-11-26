package client.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Client
import de.luckymcdev.foundryengine.post.PostProcessingMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class ScreenEffectsFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		if (!PostProcessingMod.isEnabled()) {
			FeatureTestSupport.skip("post-processing built-in effect registry", "post-processing module is disabled")
			return
		}

		FeatureTestSupport.check("post-processing built-in effect registry") {
			def effects = Client.getPostEffectManager()
			assert effects != null
			assert effects.getBlack().getId() != null
			assert effects.getStar().getId() != null
			assert effects.getCircle().getId() != null
			assert effects.getCinematic().getId() != null
			assert effects.getGrayscale().getId() != null
			assert effects.getSepia().getId() != null
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("screen effects")
	}
}
