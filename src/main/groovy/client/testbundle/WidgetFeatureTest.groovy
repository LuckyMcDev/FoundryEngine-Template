package client.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.ui.client.widget.ButtonWidget
import de.luckymcdev.foundryengine.ui.client.widget.PanelWidget
import de.luckymcdev.foundryengine.util.common.color.Color

class WidgetFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("Foundry UI widget configuration") {
			def panel = new PanelWidget()
			panel.setBackgroundColor(Color.LIGHT_GRAY)
			panel.setBorder(Color.RED, 2)

			def button = new ButtonWidget({ mouseX, mouseY, mouseButton -> })
			button.setHoverColor(Color.CYAN)

			assert panel.getBackgroundColor().argb() == Color.LIGHT_GRAY.argb()
			assert panel.getBorderColor().argb() == Color.RED.argb()
			assert panel.getBorderThickness() == 2
			assert button.getHoverColor().argb() == Color.CYAN.argb()
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("UI widgets")
	}
}
