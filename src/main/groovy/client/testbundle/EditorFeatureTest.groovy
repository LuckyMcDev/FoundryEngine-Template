package client.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Client
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class EditorFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("in-game editor managers and panels") {
			def editor = Client.getEditorManager()
			assert editor != null
			assert editor.getPanels() != null
			assert !editor.getPanels().isEmpty()
			assert Client.getHotKeyManager() != null
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("in-game editor")
	}
}
