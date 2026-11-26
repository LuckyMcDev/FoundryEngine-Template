package common.testbundle.command

import common.testbundle.TB
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.game.GameMod
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

import static common.testbundle.command.TestBundleCommands.*

class InteractiveStageCommand implements BundleEntrypoint {
	private static final Identifier STAGE_ID = TB.id("testbundle_stage")
	private static final Identifier CHILD_STAGE_ID = TB.id("testbundle_child")

	@Override
	void onLoad() {
		registerSubcommand(Commands.literal("stage")
				.then(Commands.literal("create").executes { context -> createStages(context) })
				.then(Commands.literal("complete").executes { context -> completeStage(context) })
				.then(Commands.literal("remove").executes { context -> removeStages(context) }))
		TB.log("Registered /testbundle stage create|complete|remove", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive stage commands")
	}

	private static int createStages(context) {
		def source = context.source
		if (!ensureEnabled(source, GameMod.isEnabled(), "game")) return 0

		def registry = Common.getGameStageHandler().getStageRegistry()
		registry.register(STAGE_ID, Component.literal("Test Bundle Stage"), Component.literal("A test stage for progression"))
		registry.register(CHILD_STAGE_ID, Component.literal("Test Bundle Child"), Component.literal("A child test stage"), STAGE_ID)

		TB.log("[TestBundle] PASS: registered stages {} and {} with parent relationship",
				[STAGE_ID, CHILD_STAGE_ID] as Object[])
		success(source, "Test stages registered. Complete them with /testbundle stage complete.")
		1
	}

	private static int completeStage(context) {
		def source = context.source
		if (!ensureEnabled(source, GameMod.isEnabled(), "game")) return 0

		ServerPlayer player = source.getPlayerOrException()
		Common.getGameStageHandler().addStage(player, STAGE_ID)

		TB.log("[TestBundle] PASS: granted stage {} to player {}", [STAGE_ID, player.getGameProfile().name()] as Object[])
		success(source, "Test stage completed. Check your progression!")
		1
	}

	private static int removeStages(context) {
		def source = context.source
		if (!ensureEnabled(source, GameMod.isEnabled(), "game")) return 0

		def registry = Common.getGameStageHandler().getStageRegistry()
		registry.unregister(CHILD_STAGE_ID)
		registry.unregister(STAGE_ID)

		TB.log("[TestBundle] PASS: removed stages {} and {}", [STAGE_ID, CHILD_STAGE_ID] as Object[])
		success(source, "Test stages removed.")
		1
	}
}