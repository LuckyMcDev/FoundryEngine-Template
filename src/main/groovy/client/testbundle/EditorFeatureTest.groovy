package client.testbundle

import common.testbundle.TB
import de.luckymcdev.foundryengine.Client
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class EditorFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		TB.check("in-game editor managers and panels") {
			def editor = Client.getEditorManager()
			assert editor != null
			assert editor.getPanels() != null
			assert !editor.getPanels().isEmpty()
			assert Client.getHotKeyManager() != null

			Client.getEditorManager().register(TestBundlePanel.INSTANCE)
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("in-game editor")
	}
}
