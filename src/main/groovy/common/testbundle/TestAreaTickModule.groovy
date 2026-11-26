package common.testbundle

import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.area.common.Area
import de.luckymcdev.foundryengine.area.common.module.AreaTickModule
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel

final class TestAreaTickModule implements AreaTickModule {
	static final Identifier ID = TB.id("area_tick_probe")
	static final TestAreaTickModule INSTANCE = new TestAreaTickModule()

	private TestAreaTickModule() {}

	@Override
	Identifier id() {
		ID
	}

	@Override
	void tick(ServerLevel level, Area area) {
		def data = area.getModuleData(ID)
		int ticks = data.getIntOr("ticks", 0) + 1
		data.putInt("ticks", ticks)

		if (ticks == 1 || ticks % 20 == 0) {
			TB.logD("[TestBundle] Area {} tick {}", [area.id(), ticks] as Object[])
			level.players().each { player ->
				if (area.contains(player.blockPosition())) {
					player.displayClientMessage(
							Component.literal("TestBundle area tick: ${ticks}/200"), true)
				}
			}
		}

		if (ticks >= 200) {
			Common.getAreaManager().remove(null, area)
			TB.log("[TestBundle] PASS: area tick test completed 200 ticks: {}", [area.id()] as Object[])
		}
	}
}
