package common.testbundle

import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class BundleScriptingFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("bundle discovery and Groovy runtime") {
			def bundle = Common.getBundleManager()?.getBundle(FeatureTestSupport.BUNDLE_ID)
			assert bundle != null: "TestBundle was not discovered"
			assert bundle.info().id() == FeatureTestSupport.BUNDLE_ID
			assert Common.getScriptManager()?.runtime(FeatureTestSupport.BUNDLE_ID)?.isPresent()
		}

		FeatureTestSupport.check("bundle configuration and lifecycle services") {
			def bundle = Common.getBundleManager().getBundle(FeatureTestSupport.BUNDLE_ID)
			assert bundle.configSpec() != null
			assert bundle.bundleFiles() != null
			assert Common.getBundleManager().getLifecycleDispatcher() != null
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("bundle scripting")
	}
}
