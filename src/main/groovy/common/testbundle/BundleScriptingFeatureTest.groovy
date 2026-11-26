package common.testbundle

import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class BundleScriptingFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		TB.check("bundle discovery and Groovy runtime") {
			def bundle = Common.getBundleManager()?.getBundle(TB.BUNDLE_ID)
			assert bundle != null: "TestBundle was not discovered"
			assert bundle.info().id() == TB.BUNDLE_ID
			assert Common.getScriptManager()?.runtime(TB.BUNDLE_ID)?.isPresent()
		}

		TB.check("bundle configuration and lifecycle services") {
			def bundle = Common.getBundleManager().getBundle(TB.BUNDLE_ID)
			assert bundle.configSpec() != null
			assert bundle.bundleFiles() != null
			assert Common.getBundleManager().getLifecycleDispatcher() != null
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("bundle scripting")
	}
}
