package common.testbundle.command

import com.mojang.brigadier.arguments.StringArgumentType
import common.testbundle.TB
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.cutscene.CutsceneMod
import de.luckymcdev.foundryengine.cutscene.common.model.Cutscene
import de.luckymcdev.foundryengine.cutscene.common.util.LerpType
import de.luckymcdev.foundryengine.easing.common.BezierPath
import de.luckymcdev.foundryengine.easing.common.BezierSpline
import de.luckymcdev.foundryengine.network.common.packet.editor.CutscenePacket
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import de.luckymcdev.foundryengine.waypoint.WaypointMod
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.commands.SharedSuggestionProvider
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.IdentifierArgument
import net.minecraft.commands.arguments.TimeArgument
import net.minecraft.nbt.CompoundTag
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerLevel
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.phys.Vec2
import net.minecraft.world.phys.Vec3
import net.neoforged.neoforge.network.PacketDistributor

import static common.testbundle.command.TestBundleCommands.*

class InteractiveCutsceneCommand implements BundleEntrypoint {
	private static final String DEMO_CUTSCENE = "testbundle_environment"
	private static final String WAYPOINT_CUTSCENE = "testbundle_waypoint_cutscene"
	private static final int LENGTH = 100

	@Override
	void onLoad() {
		def sceneSuggestions = { ctx, builder ->
			SharedSuggestionProvider.suggestResource(
					Common.getCutsceneManager().getSuggestions(ctx.source.getLevel()), builder)
		}
		def easingSuggestions = { ctx, builder ->
			SharedSuggestionProvider.suggest(LerpType.values()*.name(), builder)
		}

		def holdEnd = Commands.argument("holdEnd", TimeArgument.time(0)).executes { ctx -> play(ctx) }
		def holdStart = Commands.argument("holdStart", TimeArgument.time(0)).executes { ctx -> play(ctx) }.then(holdEnd)
		def easing = Commands.argument("easing", StringArgumentType.word()).suggests(easingSuggestions).executes { ctx -> play(ctx) }.then(holdStart)
		def length = Commands.argument("length", TimeArgument.time(0)).executes { ctx -> play(ctx) }.then(easing)
		def name = Commands.argument("name", IdentifierArgument.id()).suggests(sceneSuggestions).executes { ctx -> play(ctx) }.then(length)
		def player = Commands.argument("player", EntityArgument.player()).then(name)
		def playCmd = Commands.literal("play").then(player)

		registerSubcommand(Commands.literal("cutscene")
				.then(Commands.literal("start").executes { ctx -> startDemo(ctx) })
				.then(Commands.literal("waypoint").executes { ctx -> startWaypoint(ctx) })
				.then(Commands.literal("stop").executes { ctx -> stopCutscene(ctx) })
				.then(Commands.literal("resetAll")
						.then(Commands.literal("confirm").executes { ctx -> resetAll(ctx) }))
				.then(Commands.literal("list").executes { ctx -> listCutscenes(ctx) })
				.then(Commands.literal("add")
						.then(Commands.argument("name", StringArgumentType.word())
								.executes { ctx -> addCutscene(ctx) }))
				.then(Commands.literal("remove")
						.then(Commands.argument("name", IdentifierArgument.id())
								.suggests(sceneSuggestions)
								.executes { ctx -> removeCutscene(ctx) }))
				.then(Commands.literal("linearize")
						.then(Commands.argument("name", IdentifierArgument.id())
								.suggests(sceneSuggestions)
								.executes { ctx -> linearizeCutscene(ctx) }))
				.then(Commands.literal("cancel")
						.executes { ctx -> cancelSelf(ctx) }
						.then(Commands.argument("player", EntityArgument.player())
								.executes { ctx -> cancelCutscene(ctx) }))
				.then(playCmd))
		TB.log("Registered /testbundle cutscene start|waypoint|stop|resetAll|list|add|remove|linearize|cancel|play", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive cutscene commands")
	}

	private static int startDemo(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0

		ServerPlayer player = source.getPlayerOrException()
		if (!startPlayback(source, player, DEMO_CUTSCENE, createDemoCutscene(player), "SINE_IN_OUT")) return 0

		success(source, "Test cutscene started. Run /testbundle cutscene stop to remove it.")
		TB.log("[TestBundle] PASS: registered and started cutscene for {}",
				[player.getGameProfile().name()] as Object[])
		1
	}

	private static int startWaypoint(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		if (!ensureEnabled(source, WaypointMod.isEnabled(), "waypoint")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def waypoint = InteractiveWaypointCommand.find(player)
		if (waypoint == null) {
			return fail(source, "No TestBundle waypoint found. Create one first with /testbundle waypoint create")
		}

		Vec3 start = player.getEyePosition()
		Vec3 end = new Vec3(waypoint.x(), waypoint.y(), waypoint.z())
		if (!startPlayback(source, player, WAYPOINT_CUTSCENE, createWaypointCutscene(player, start, end), "LINEAR")) return 0

		success(source, "Cutscene to waypoint started. Run /testbundle cutscene stop to remove it.")
		TB.log("[TestBundle] PASS: started cutscene from player to waypoint {}", [waypoint.name()] as Object[])
		1
	}

	private static int stopCutscene(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0

		ServerPlayer player = source.getPlayerOrException()
		def sessionManager = Common.getCutsceneSessionManager()
		if (sessionManager.inCutscene(player)) {
			sessionManager.cancelCutscene(player)
			def cancelTag = new CompoundTag()
			cancelTag.putBoolean("Cancel", true)
			PacketDistributor.sendToPlayer(player, new CutscenePacket(cancelTag))
		}

		def manager = Common.getCutsceneManager()
		def dimension = player.level().dimension()
		boolean removed = [DEMO_CUTSCENE, WAYPOINT_CUTSCENE].collect { manager.remove(dimension, it) }.any()
		manager.syncToAll()

		success(source, removed ? "Test cutscenes removed." : "No TestBundle cutscene was registered.")
		TB.log("Stopped and removed TestBundle cutscenes for {}", [player.getGameProfile().name()] as Object[])
		1
	}

	private static boolean startPlayback(CommandSourceStack source, ServerPlayer player, String name, Cutscene cutscene, String easing) {
		def dimension = player.level().dimension()
		def manager = Common.getCutsceneManager()
		manager.remove(dimension, name)

		cutscene.setDefaultLength(LENGTH)
		cutscene.setDefaultEasing(easing)
		if (!manager.add(dimension, cutscene)) {
			fail(source, "Could not register the TestBundle cutscene " + name)
			return false
		}
		manager.syncToAll()

		Common.getCutsceneSessionManager().addInstance(player, LENGTH)

		def playTag = new CompoundTag()
		playTag.putString("PlayName", name)
		playTag.putString("LerpType", easing)
		playTag.putInt("Length", LENGTH)
		playTag.putInt("holdStart", 0)
		playTag.putInt("holdEnd", 0)
		PacketDistributor.sendToPlayer(player, new CutscenePacket(playTag))
		true
	}

	private static int resetAll(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerLevel level = source.getLevel()
		def manager = Common.getCutsceneManager()
		manager.clear(level.dimension())
		manager.syncToAll()
		success(source, "All cutscenes removed.")
		1
	}

	private static int listCutscenes(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerLevel level = source.getLevel()
		def cutscenes = Common.getCutsceneManager().getCutscenes(level.dimension())
		success(source, "There are " + cutscenes.size() + " cutscenes:")
		for (def cutscene : cutscenes) {
			success(source, "  " + cutscene.getName())
		}
		1
	}

	private static int addCutscene(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerPlayer player = source.getPlayerOrException()
		String name = StringArgumentType.getString(ctx, "name")
		ServerLevel level = source.getLevel()
		def manager = Common.getCutsceneManager()
		if (manager.find(level.dimension(), name) != null) {
			return fail(source, "Cutscene of name [" + name + "] already exists!")
		}
		BezierPath path = new BezierPath(player.getEyePosition())
		Vec2 rot = new Vec2(player.getXRot(), player.getYRot())
		manager.add(level.dimension(), new Cutscene(name, rot, rot, path))
		manager.syncToAll()
		success(source, "Added cutscene: " + name)
		1
	}

	private static int removeCutscene(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerLevel level = source.getLevel()
		Identifier id = IdentifierArgument.getId(ctx, "name")
		String name = id.getPath()
		def manager = Common.getCutsceneManager()
		if (!manager.remove(level.dimension(), name)) {
			return fail(source, "No cutscene found with name: " + name)
		}
		manager.syncToAll()
		success(source, "Removed cutscene: " + name)
		1
	}

	private static int linearizeCutscene(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerLevel level = source.getLevel()
		Identifier id = IdentifierArgument.getId(ctx, "name")
		String name = id.getPath()
		def manager = Common.getCutsceneManager()
		Cutscene target = manager.find(level.dimension(), name)
		if (target == null) {
			return fail(source, "No cutscene found with name: " + name)
		}
		if (target.path.getPoints().size() != 4) {
			return fail(source, "Cutscene must have exactly 2 path nodes to linearize.")
		}
		Vec3 p1 = target.path.getPoints().getFirst().getPos()
		Vec3 p2 = target.path.getPoints().getLast().getPos()
		Vec3 tangent = p2.add(p1.subtract(p2).scale(0.5))
		target.path.getPoints().get(1).setPos(tangent)
		target.path.getPoints().get(2).setPos(tangent)
		Common.getSavedDataManager().update(manager)
		manager.syncToAll()
		success(source, "Linearized cutscene: " + name)
		1
	}

	private static int cancelSelf(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerPlayer player = source.getPlayerOrException()
		if (!Common.getCutsceneSessionManager().inCutscene(player)) {
			return fail(source, "You are not viewing any cutscenes.")
		}
		def tag = new CompoundTag()
		tag.putBoolean("Cancel", true)
		PacketDistributor.sendToPlayer(player, new CutscenePacket(tag))
		Common.getCutsceneSessionManager().cancelCutscene(player)
		success(source, "Cutscene cancelled.")
		1
	}

	private static int cancelCutscene(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0
		ServerPlayer player = EntityArgument.getPlayer(ctx, "player")
		if (!Common.getCutsceneSessionManager().inCutscene(player)) {
			return fail(source, player.getName().getString() + " is not viewing any cutscenes.")
		}
		def tag = new CompoundTag()
		tag.putBoolean("Cancel", true)
		PacketDistributor.sendToPlayer(player, new CutscenePacket(tag))
		Common.getCutsceneSessionManager().cancelCutscene(player)
		success(source, "Cancelled cutscene for " + player.getName().getString())
		1
	}

	private static int play(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, CutsceneMod.isEnabled(), "cutscene")) return 0

		ServerLevel level = source.getLevel()
		ServerPlayer targetPlayer = EntityArgument.getPlayer(ctx, "player")
		Identifier id = IdentifierArgument.getId(ctx, "name")
		String name = id.getPath()

		def manager = Common.getCutsceneManager()
		Cutscene cutscene = manager.find(level.dimension(), name)

		if (cutscene == null) {
			return fail(source, "No cutscene found with name: " + name)
		}

		int length = getOptionalInt(ctx, "length", cutscene.getDefaultLength())
		int holdStart = getOptionalInt(ctx, "holdStart", cutscene.getDefaultHoldStart())
		int holdEnd = getOptionalInt(ctx, "holdEnd", cutscene.getDefaultHoldEnd())
		String easingName = getOptionalString(ctx, "easing", cutscene.getDefaultEasing())
		LerpType easing = LerpType.fromString(easingName)

		def tag = new CompoundTag()
		tag.putString("PlayName", name)
		tag.putString("LerpType", easing.name())
		tag.putInt("Length", length)
		tag.putInt("holdStart", holdStart)
		tag.putInt("holdEnd", holdEnd)

		manager.syncToAll()
		int total = length + holdStart + holdEnd + cutscene.getTotalAnchorHoldTicks()
		Common.getCutsceneSessionManager().addInstance(targetPlayer, total)
		PacketDistributor.sendToPlayer(targetPlayer, new CutscenePacket(tag))
		1
	}

	private static int getOptionalInt(ctx, String key, int fallback) {
		try {
			return ctx.getArgument(key, Integer.class)
		} catch (IllegalArgumentException ex) {
			return fallback
		}
	}

	private static String getOptionalString(ctx, String key, String fallback) {
		try {
			return StringArgumentType.getString(ctx, key)
		} catch (IllegalArgumentException ex) {
			return fallback
		}
	}

	private static Cutscene createDemoCutscene(ServerPlayer player) {
		float yaw = (float) Math.toRadians(player.getYRot())
		Vec3 direction = new Vec3(-Math.sin(yaw), 0, Math.cos(yaw))
		Vec3 start = player.getEyePosition()
		Vec3 middle = start.add(direction.scale(3)).add(0, 1.5, 0)
		Vec3 end = start.add(direction.scale(7)).add(0, 1, 0)

		BezierPath path = buildPath(start, middle, end, direction.scale(1.5))
		Vec2 initial = new Vec2(player.getXRot(), player.getYRot())
		Vec2 target = new Vec2((float) (player.getXRot() - 8), (float) (player.getYRot() + 35))
		new Cutscene(DEMO_CUTSCENE, initial, target, path)
	}

	private static Cutscene createWaypointCutscene(ServerPlayer player, Vec3 start, Vec3 end) {
		Vec3 delta = end.subtract(start)
		Vec3 middle = start.add(delta.scale(0.5)).add(0, 2, 0)

		BezierPath path = buildPath(start, middle, end, delta.scale(0.25))
		Vec2 initial = new Vec2(player.getXRot(), player.getYRot())
		Vec2 target = new Vec2(45f, (float) (player.getYRot() + 90))
		new Cutscene(WAYPOINT_CUTSCENE, initial, target, path)
	}

	/** Two-spline path start -> middle -> end; handle offsets the inner control points along the travel direction. */
	private static BezierPath buildPath(Vec3 start, Vec3 middle, Vec3 end, Vec3 handle) {
		BezierPath path = new BezierPath(start)
		BezierSpline first = new BezierSpline(path.getPoints().getFirst(), path, middle)
		path.splines.set(0, first)
		BezierSpline second = new BezierSpline(
				first,
				middle.add(handle).add(0, 1, 0),
				end.subtract(handle).add(0, 1, 0),
				end,
				path)
		path.splines.add(second)
		path.updateLUT()
		path
	}
}