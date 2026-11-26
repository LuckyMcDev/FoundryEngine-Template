package common.testbundle.command

import common.testbundle.TB
import common.testbundle.TestAreaTickModule
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.area.AreaMod
import de.luckymcdev.foundryengine.area.common.AABBArea
import de.luckymcdev.foundryengine.cutscene.CutsceneMod
import de.luckymcdev.foundryengine.cutscene.common.model.Cutscene
import de.luckymcdev.foundryengine.easing.common.BezierPath
import de.luckymcdev.foundryengine.easing.common.BezierSpline
import de.luckymcdev.foundryengine.event.common.CommandEvents
import de.luckymcdev.foundryengine.network.common.packet.editor.CutscenePacket
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.util.common.color.Color
import net.minecraft.commands.Commands
import net.minecraft.nbt.CompoundTag
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.server.permissions.Permissions
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor

class TestEnvironmentCommand implements BundleEntrypoint {
	private static final String CUTSCENE_NAME = "testbundle_environment"
	private static final int CUTSCENE_LENGTH = 100

	@Override
	void onLoad() {
		CommandEvents.register { event ->
			def command = Commands.literal("testbundle")
					.requires { source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) }
					.then(Commands.literal("cutscene").executes { context -> startCutscene(context) })
					.then(Commands.literal("cutscene-stop").executes { context -> stopCutscene(context) })
					.then(Commands.literal("area").executes { context -> startAreaTest(context) })
					.then(Commands.literal("area-stop").executes { context -> stopAreaTest(context) })
			event.dispatcher.register(command)
		}
		TB.log("Registered /testbundle cutscene and area test commands", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive test commands")
	}

	private static int startCutscene(context) {
		def source = context.source
		if (!CutsceneMod.isEnabled()) {
			source.sendFailure(Component.literal("FoundryEngine cutscene module is disabled"))
			return 0
		}

		ServerPlayer player = source.getPlayerOrException()
		def level = player.level()
		def manager = Common.getCutsceneManager()
		manager.remove(level.dimension(), CUTSCENE_NAME)

		Cutscene cutscene = createDemoCutscene(player)
		if (!manager.add(level.dimension(), cutscene)) {
			source.sendFailure(Component.literal("Could not register the TestBundle cutscene"))
			return 0
		}
		manager.syncToAll()

		def sessionManager = Common.getCutsceneSessionManager()
		sessionManager.addInstance(player, CUTSCENE_LENGTH)

		def playTag = new CompoundTag()
		playTag.putString("PlayName", CUTSCENE_NAME)
		playTag.putString("LerpType", "SINE_IN_OUT")
		playTag.putInt("Length", CUTSCENE_LENGTH)
		playTag.putInt("holdStart", 0)
		playTag.putInt("holdEnd", 0)
		PacketDistributor.sendToPlayer(player, new CutscenePacket(playTag))

		source.sendSuccess(
				() -> Component.literal("Test cutscene started. Run /testbundle cutscene-stop to remove it."),
				false)
		TB.log("[TestBundle] PASS: registered and started cutscene for {}", [player.getGameProfile().name()] as Object[])
		1
	}

	private static Cutscene createDemoCutscene(ServerPlayer player) {
		float yawRadians = (float) Math.toRadians(player.getYRot())
		Vec3 direction = new Vec3(-Math.sin(yawRadians), 0, Math.cos(yawRadians))
		Vec3 start = player.getEyePosition()
		Vec3 middle = start.add(direction.scale(3)).add(0, 1.5, 0)
		Vec3 end = start.add(direction.scale(7)).add(0, 1, 0)

		BezierPath path = new BezierPath(start)
		BezierSpline first = new BezierSpline(path.getPoints().getFirst(), path, middle)
		path.splines.set(0, first)
		BezierSpline second = new BezierSpline(
				first,
				middle.add(direction.scale(1.5)).add(0, 1, 0),
				end.subtract(direction.scale(1.5)).add(0, 1, 0),
				end,
				path)
		path.splines.add(second)
		path.updateLUT()

		Vec2 initialRotation = new Vec2(player.getXRot(), player.getYRot())
		float xRot = (float) (player.getXRot() - 8)
		float yRot = (float) (player.getYRot() + 35)
		Vec2 finalRotation = new Vec2(xRot, yRot)
		def cutscene = new Cutscene(CUTSCENE_NAME, initialRotation, finalRotation, path)
		cutscene.setDefaultLength(CUTSCENE_LENGTH)
		cutscene.setDefaultEasing("SINE_IN_OUT")
		cutscene
	}

	private static int stopCutscene(context) {
		def source = context.source
		if (!CutsceneMod.isEnabled()) {
			source.sendFailure(Component.literal("FoundryEngine cutscene module is disabled"))
			return 0
		}

		ServerPlayer player = source.getPlayerOrException()
		def level = player.level()
		def sessionManager = Common.getCutsceneSessionManager()
		if (sessionManager.inCutscene(player)) {
			sessionManager.cancelCutscene(player)
			def cancelTag = new CompoundTag()
			cancelTag.putBoolean("Cancel", true)
			PacketDistributor.sendToPlayer(player, new CutscenePacket(cancelTag))
		}

		def manager = Common.getCutsceneManager()
		boolean removed = manager.remove(level.dimension(), CUTSCENE_NAME)
		manager.syncToAll()
		source.sendSuccess(
				() -> Component.literal(removed ? "Test cutscene removed." : "No TestBundle cutscene was registered."),
				false)
		TB.log("Stopped and removed TestBundle cutscene for {}", [player.getGameProfile().getName()] as Object[])
		1
	}

	private static int startAreaTest(context) {
		def source = context.source
		if (!AreaMod.isEnabled()) {
			source.sendFailure(Component.literal("FoundryEngine area module is disabled"))
			return 0
		}

		ServerPlayer player = source.getPlayerOrException()
		def manager = Common.getAreaManager()
		manager.registerModuleType(TestAreaTickModule.INSTANCE)

		def areaId = TB.id("area_tick_${player.getUUID()}")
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

		source.sendSuccess(
				() -> Component.literal("Area tick test active for 10 seconds. Stay inside; watch the action bar."),
				false)
		TB.log("Started TestBundle area tick test {}", [areaId] as Object[])
		1
	}

	private static int stopAreaTest(context) {
		def source = context.source
		if (!AreaMod.isEnabled()) {
			source.sendFailure(Component.literal("FoundryEngine area module is disabled"))
			return 0
		}

		ServerPlayer player = source.getPlayerOrException()
		def manager = Common.getAreaManager()
		def area = manager.getArea(TB.id("area_tick_${player.getUUID()}"))
		if (area == null) {
			source.sendFailure(Component.literal("No active TestBundle area tick test"))
			return 0
		}
		manager.remove(null, area)
		source.sendSuccess(() -> Component.literal("Area tick test stopped."), false)
		TB.log("Stopped TestBundle area tick test {}", [area.id()] as Object[])
		1
	}
}
