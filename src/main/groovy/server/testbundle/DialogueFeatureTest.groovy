package server.testbundle

import common.testbundle.FeatureTestSupport
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.dialogue.DialogueMod
import de.luckymcdev.foundryengine.dialogue.common.DialogueNode
import de.luckymcdev.foundryengine.dialogue.common.DialogueOption
import de.luckymcdev.foundryengine.dialogue.common.DialogueTree
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class DialogueFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		def id = FeatureTestSupport.id("dialogue_smoke_test")
		def createTree = {
			def tree = new DialogueTree(id, "start")
			def start = new DialogueNode("start", "Tester", "Choose an option.")
			start.getOptions().add(new DialogueOption("continue", "Continue", "end"))
			tree.addNode(start)
			tree.addNode(new DialogueNode("end", "Tester", "Complete."))
			tree
		}

		FeatureTestSupport.check("dialogue tree, choices, and NBT round trip") {
			def tree = createTree()
			def start = tree.getNode("start")
			assert tree.getNode(tree.getRootNodeId()) == start
			assert start.getOptions().first().getTargetNodeId() == "end"
			def restored = DialogueTree.fromNbt(id, tree.toNbt())
			assert restored.getNode("start").getOptions().size() == 1
			assert restored.getNode("end") != null
		}

		if (!DialogueMod.isEnabled()) {
			FeatureTestSupport.skip("dialogue manager registration", "dialogue module is disabled")
		} else {
			FeatureTestSupport.check("dialogue manager registration and removal") {
				def manager = Common.getDialogueManager()
				assert manager != null
				def tree = createTree()
				manager.registerTree(tree)
				assert manager.getTree(id) == tree
				manager.unregisterTree(id)
				assert manager.getTree(id) == null
			}
		}
	}

	@Override
	void onUnload() {
		FeatureTestSupport.unloaded("dialogues")
	}
}
