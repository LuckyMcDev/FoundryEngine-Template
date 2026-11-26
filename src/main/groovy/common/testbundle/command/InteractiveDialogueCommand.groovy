package common.testbundle.command

import com.mojang.brigadier.arguments.IntegerArgumentType
import common.testbundle.TB
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.dialogue.DialogueMod
import de.luckymcdev.foundryengine.dialogue.common.DialogueDisplayMode
import de.luckymcdev.foundryengine.dialogue.common.DialogueNode
import de.luckymcdev.foundryengine.dialogue.common.DialogueOption
import de.luckymcdev.foundryengine.dialogue.common.DialogueTree
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint
import net.minecraft.commands.Commands
import net.minecraft.commands.arguments.EntityArgument
import net.minecraft.commands.arguments.IdentifierArgument
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer

import static common.testbundle.command.TestBundleCommands.*

class InteractiveDialogueCommand implements BundleEntrypoint {
	private static final String DIALOGUE_ID = "testbundle_interactive"
	private static final String SPEAKER = "Test Guide"

	@Override
	void onLoad() {
		registerSubcommand(Commands.literal("dialogue")
				.then(Commands.literal("create").executes { ctx -> createDialogue(ctx) })
				.then(Commands.literal("remove").executes { ctx -> removeDialogue(ctx) })
				.then(Commands.literal("start")
						.executes { ctx -> startTest(ctx, DialogueDisplayMode.SCREEN) }
						.then(Commands.argument("tree", IdentifierArgument.id())
								.executes { ctx -> startForSelf(ctx, DialogueDisplayMode.SCREEN) }
								.then(Commands.literal("screen")
										.executes { ctx -> startForSelf(ctx, DialogueDisplayMode.SCREEN) }
										.then(Commands.argument("player", EntityArgument.player())
												.executes { ctx -> startForPlayer(ctx, DialogueDisplayMode.SCREEN) }))
								.then(Commands.literal("chat")
										.executes { ctx -> startForSelf(ctx, DialogueDisplayMode.CHAT) }
										.then(Commands.argument("player", EntityArgument.player())
												.executes { ctx -> startForPlayer(ctx, DialogueDisplayMode.CHAT) }))))
				.then(Commands.literal("list").executes { ctx -> listTrees(ctx) })
				.then(Commands.literal("next").executes { ctx -> advance(ctx) })
				.then(Commands.literal("select")
						.then(Commands.argument("index", IntegerArgumentType.integer(1))
								.executes { ctx -> selectOption(ctx) }))
				.then(Commands.literal("end")
						.executes { ctx -> endSelf(ctx) }
						.then(Commands.argument("player", EntityArgument.player())
								.executes { ctx -> endPlayer(ctx) })))
		TB.log("Registered /testbundle dialogue create|remove|start|list|next|select|end", [] as Object[])
	}

	@Override
	void onUnload() {
		TB.unloaded("interactive dialogue commands")
	}

	private static int createDialogue(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, DialogueMod.isEnabled(), "dialogue")) return 0

		def tree = createInteractiveTree()
		Common.getDialogueManager().registerTree(tree)

		TB.log("[TestBundle] PASS: registered interactive dialogue tree {}", [tree.id] as Object[])
		success(source, "Test dialogue registered. Run /testbundle dialogue start to open it. Run /testbundle dialogue remove to remove it.")
		1
	}

	private static int removeDialogue(ctx) {
		def source = ctx.source
		if (!ensureEnabled(source, DialogueMod.isEnabled(), "dialogue")) return 0

		Common.getDialogueManager().unregisterTree(TB.id(DIALOGUE_ID))

		TB.log("[TestBundle] PASS: removed interactive dialogue tree {}", [DIALOGUE_ID] as Object[])
		success(source, "Test dialogue removed.")
		1
	}

	private static int startTest(ctx, DialogueDisplayMode mode) {
		startDialogue(ctx, ctx.source.getPlayerOrException(), TB.id(DIALOGUE_ID), mode) ? 1 : 0
	}

	private static int startForSelf(ctx, DialogueDisplayMode mode) {
		ServerPlayer player = ctx.source.getPlayerOrException()
		Identifier treeId = IdentifierArgument.getId(ctx, "tree")
		startDialogue(ctx, player, treeId, mode) ? 1 : 0
	}

	private static int startForPlayer(ctx, DialogueDisplayMode mode) {
		ServerPlayer player = EntityArgument.getPlayer(ctx, "player")
		Identifier treeId = IdentifierArgument.getId(ctx, "tree")
		startDialogue(ctx, player, treeId, mode) ? 1 : 0
	}

	private static boolean startDialogue(ctx, ServerPlayer target, Identifier treeId, DialogueDisplayMode mode) {
		def source = ctx.source
		def mgr = Common.getDialogueManager()
		def tree = mgr.getTree(treeId)
		if (tree == null) {
			fail(source, "Dialogue tree not found: " + treeId)
			return false
		}
		mgr.startDialogue(target, treeId, mode)
		success(source, "Started dialogue '" + treeId + "' (" + mode.name().toLowerCase() + ") for " + target.getName().getString())
		true
	}

	private static int advance(ctx) {
		def source = ctx.source
		ServerPlayer player = source.getPlayerOrException()
		def mgr = Common.getDialogueManager()
		if (!mgr.hasActiveSession(player)) {
			return fail(source, "No active dialogue.")
		}
		mgr.advanceNext(player)
		1
	}

	private static int selectOption(ctx) {
		def source = ctx.source
		ServerPlayer player = source.getPlayerOrException()
		int index = IntegerArgumentType.getInteger(ctx, "index") - 1
		def mgr = Common.getDialogueManager()
		def session = mgr.getSession(player)
		if (session == null || session.isEnded()) {
			return fail(source, "No active dialogue.")
		}
		def tree = mgr.getTree(session.getTreeId())
		if (tree == null) {
			return fail(source, "Dialogue tree not found: " + session.getTreeId())
		}
		def node = tree.getNode(session.getCurrentNodeId())
		if (node == null) {
			return fail(source, "Dialogue node not found: " + session.getCurrentNodeId())
		}
		def options = node.getOptions()
		if (index < 0 || index >= options.size()) {
			return fail(source, "Invalid option index. Choose 1-" + options.size() + ".")
		}
		mgr.selectOption(player, options.get(index).getId())
		1
	}

	private static int endSelf(ctx) {
		def source = ctx.source
		ServerPlayer player = source.getPlayerOrException()
		Common.getDialogueManager().endDialogue(player)
		success(source, "Dialogue ended.")
		1
	}

	private static int endPlayer(ctx) {
		def source = ctx.source
		ServerPlayer player = EntityArgument.getPlayer(ctx, "player")
		Common.getDialogueManager().endDialogue(player)
		success(source, "Ended dialogue for " + player.getName().getString())
		1
	}

	private static int listTrees(ctx) {
		def source = ctx.source
		def trees = Common.getDialogueManager().getTrees()
		if (trees.isEmpty()) {
			success(source, "No dialogue trees registered.")
		} else {
			success(source, "Registered dialogue trees (" + trees.size() + "):")
			for (def t : trees) {
				int nodes = t.getNodes().size()
				success(source, "  " + t.getId() + " (" + nodes + " nodes, root: " + t.getRootNodeId() + ")")
			}
		}
		1
	}

	private static DialogueTree createInteractiveTree() {
		def tree = new DialogueTree(TB.id(DIALOGUE_ID), "start")

		def startNode = new DialogueNode("start", SPEAKER,
				"Welcome to the TestBundle dialogue system! Choose an option to continue.")
		startNode.getOptions().add(new DialogueOption("option_areas", "Learn about areas", "areas"))
		startNode.getOptions().add(new DialogueOption("option_cutscenes", "Learn about cutscenes", "cutscenes"))
		startNode.getOptions().add(new DialogueOption("option_waypoints", "Learn about waypoints", "waypoints"))
		startNode.getOptions().add(new DialogueOption("option_stages", "Learn about stages", "stages"))
		startNode.getOptions().add(new DialogueOption("option_dialogue_commands", "Learn about dialogue commands", "dialogue_commands"))
		tree.addNode(startNode)

		tree.addNode(infoNode("areas",
				"Areas are defined regions in the world that can trigger events or modules when players enter them. Try /testbundle area start."))
		tree.addNode(infoNode("cutscenes",
				"Cutscenes control camera movement and can create cinematic sequences with custom paths and timing. Try /testbundle cutscene start."))
		tree.addNode(infoNode("waypoints",
				"Waypoints are navigation markers that can be used for travel systems or objective locations. Try /testbundle waypoint create."))
		tree.addNode(infoNode("stages",
				"Stages track player progression and can form a parent/child hierarchy. Try /testbundle stage create, then /testbundle stage complete."))
		tree.addNode(infoNode("dialogue_commands",
				"Dialogue commands: /testbundle dialogue create|remove|start|list|next|select|end."))

		tree
	}

	private static DialogueNode infoNode(String id, String text) {
		def node = new DialogueNode(id, SPEAKER, text)
		node.getOptions().add(new DialogueOption("back", "Back to main", "start"))
		node
	}
}