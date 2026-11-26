package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.game.GameMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.network.chat.Component

class StageProgressionFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		if (!GameMod.isEnabled()) {
			FeatureTestSupport.skip("stage registration and parent progression", "game module is disabled")
		} else {
			FeatureTestSupport.check("stage registration and parent progression") {
				def handler = Common.getGameStageHandler()
				assert handler != null
				def registry = handler.getStageRegistry()
				def parent = FeatureTestSupport.id("smoke_test_parent")
				def child = FeatureTestSupport.id("smoke_test_child")
				registry.register(parent, Component.literal("Test Parent"), Component.literal("Parent stage"))
				registry.register(child, Component.literal("Test Child"), Component.literal("Child stage"), parent)

				assert registry.contains(parent)
				assert registry.get(child) != null
				assert registry.getParents(child) == [parent]
				assert handler.item() != null
				assert handler.blocks() != null
				assert handler.recipes() != null
				assert handler.mobs() != null
				assert handler.dimensions() != null
			}
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("progression stages")
	}
}
