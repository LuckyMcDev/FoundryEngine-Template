package client.testbundle

import common.testbundle.TB
import de.luckymcdev.foundryengine.Client
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.skybox.SkyboxMod
import de.luckymcdev.foundryengine.skybox.client.SkyboxType
import net.minecraft.world.level.Level

class SkyboxFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		if (!SkyboxMod.isEnabled()) {
			TB.skip("skybox testing", "skybox module is disabled")
			return
		}

		TB.check("skybox testing") {
			def mgr = Client.getSkyboxManager()
			assert mgr != null

			mgr.enable(Level.OVERWORLD, SkyboxType.TEXTURE)
		}

	}

	@Override
	void onUnload() {
		TB.unloaded("skybox testing")
	}
}