package client.testbundle

import common.testbundle.TB
import de.luckymcdev.foundryengine.event.common.ClientEvents
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import net.minecraft.client.Minecraft

class TestEnvironmentOverlayFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		ClientEvents.renderGui { event ->
			def minecraft = Minecraft.getInstance()
			if (minecraft.level == null || minecraft.player == null) {
				return
			}

			def graphics = event.getGuiGraphics()
			def font = minecraft.font
			def text = "TestBundle Environment"
			int textWidth = font.width(text)
			int x = Math.max(4, minecraft.getWindow().getGuiScaledWidth() - textWidth - 9)

			graphics.text(font, text, x, 8, Color.WHITE.argb(), true)
		}
		TB.log("Registered TestBundle in-game environment overlay", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("test environment overlay")
	}
}
