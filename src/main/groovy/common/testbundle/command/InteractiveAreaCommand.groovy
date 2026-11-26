package common.testbundle.command

import common.testbundle.TB
import common.testbundle.TestAreaTickModule
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.area.AreaMod
import de.luckymcdev.foundryengine.area.common.AABBArea
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import net.minecraft.commands.Commands
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec3

import static common.testbundle.command.TestBundleCommands.*

class InteractiveAreaCommand implements BundleEntrypoint {

	@Override
	void onLoad() {
		registerSubcommand(Commands.literal("area")
				.then(Commands.literal("start").executes { context -> startAreaTest(context) })
				.then(Commands.literal("stop").executes { context -> stopAreaTest(context) }))
		TB.log("Registered /testbundle area start|stop", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive area commands")
	}

	private static int startAreaTest(context) {
		def source = context.source
		if (!ensureEnabled(source, AreaMod.isEnabled(), "area")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def manager = Common.getAreaManager()
		manager.registerModuleType(TestAreaTickModule.INSTANCE)

		def areaId = areaId(player)
		def oldArea = manager.getArea(areaId)
		if (oldArea != null) {
			manager.remove(null, oldArea)
		}

		def pos = player.blockPosition()
		def area = AABBArea.of(
				areaId,
				new Vec3(pos.getX() - 4, pos.getY() - 2, pos.getZ() - 4),
				new Vec3(pos.getX() + 4, pos.getY() + 3, pos.getZ() + 4),
				player.level().dimension(),
				Color.LIME)
		area.addModule(TestAreaTickModule.ID)
		manager.register(null, area)

		success(source, "Area tick test active for 10 seconds. Stay inside; watch the action bar.")
		TB.log("Started TestBundle area tick test {}", [areaId] as Object[])
		1
	}

	private static int stopAreaTest(context) {
		def source = context.source
		if (!ensureEnabled(source, AreaMod.isEnabled(), "area")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def manager = Common.getAreaManager()
		def area = manager.getArea(areaId(player))
		if (area == null) {
			return fail(source, "No active TestBundle area tick test")
		}

		manager.remove(null, area)
		success(source, "Area tick test stopped.")
		TB.log("Stopped TestBundle area tick test {}", [area.id()] as Object[])
		1
	}

	private static areaId(ServerPlayer player) {
		TB.id("area_tick_" + player.getUUID())
	}
}