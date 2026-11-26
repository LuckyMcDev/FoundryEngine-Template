package common.testbundle.command

import common.testbundle.TB
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import de.luckymcdev.foundryengine.waypoint.WaypointMod
import de.luckymcdev.foundryengine.waypoint.common.Waypoint
import net.minecraft.commands.Commands
import net.minecraft.server.level.ServerPlayer

import static common.testbundle.command.TestBundleCommands.*

class InteractiveWaypointCommand implements BundleEntrypoint {
	public static final String WAYPOINT_NAME = "testbundle_waypoint"

	@Override
	void onLoad() {
		registerSubcommand(Commands.literal("waypoint")
				.then(Commands.literal("create").executes { context -> createWaypoint(context) })
				.then(Commands.literal("remove").executes { context -> removeWaypoint(context) }))
		TB.log("Registered /testbundle waypoint create|remove", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive waypoint commands")
	}

	static Waypoint find(ServerPlayer player) {
		Common.getWaypointManager()
				.getWaypoints(player.level().dimension())
				.find { it.name() == WAYPOINT_NAME }
	}

	private static int createWaypoint(context) {
		def source = context.source
		if (!ensureEnabled(source, WaypointMod.isEnabled(), "waypoint")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def manager = Common.getWaypointManager()

		def existing = find(player)
		if (existing != null) {
			manager.removeWaypoint(player.level(), existing)
		}

		def pos = player.blockPosition()
		def waypoint = new Waypoint(WAYPOINT_NAME, "T", pos.getX(), pos.getY(), pos.getZ(), Color.CYAN)
		manager.addWaypoint(player.level(), waypoint)

		TB.log("[TestBundle] PASS: registered waypoint {} at ({}, {}, {})",
				[waypoint.name(), waypoint.x(), waypoint.y(), waypoint.z()] as Object[])
		success(source, "Test waypoint created. Run /testbundle waypoint remove to remove it.")
		1
	}

	private static int removeWaypoint(context) {
		def source = context.source
		if (!ensureEnabled(source, WaypointMod.isEnabled(), "waypoint")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def waypoint = find(player)
		if (waypoint == null) {
			return fail(source, "No TestBundle waypoint found")
		}

		Common.getWaypointManager().removeWaypoint(player.level(), waypoint)
		TB.log("[TestBundle] PASS: removed waypoint {}", [WAYPOINT_NAME] as Object[])
		success(source, "Test waypoint removed.")
		1
	}
}