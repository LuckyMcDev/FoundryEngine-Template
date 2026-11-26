package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Server
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.world.common.level.EngineLevels
import de.luckymcdev.foundryengine.world.common.level.runtime.RuntimeLevelConfig

class RuntimeWorldsFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		FeatureTestSupport.check("temporary runtime world creation and cleanup scheduling") {
			def server = Server.getServer()
			assert server != null: "server entrypoint loaded without a server"

			def key = FeatureTestSupport.id("runtime_world_smoke_test_${System.nanoTime()}")
			def config = new RuntimeLevelConfig()
					.setGenerator(server.overworld().getChunkSource().getGenerator())
					.setSeed(key.hashCode())

			def handle = EngineLevels.get(server).openTemporaryLevel(key, config)
			try {
				assert handle.asLevel() != null
				assert handle.getRegistryKey().identifier() == key
				assert server.getLevel(handle.getRegistryKey()) == handle.asLevel()
			} finally {
				handle.delete()
			}
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("runtime worlds")
	}
}
