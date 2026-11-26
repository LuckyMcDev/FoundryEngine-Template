package client.testbundle

import common.testbundle.TB
import de.luckymcdev.foundryengine.Common
import de.luckymcdev.foundryengine.editor.client.config.PanelCategory
import de.luckymcdev.foundryengine.editor.client.panel.editor.EditorPanel
import de.luckymcdev.foundryengine.imgui.client.ImGraphicsExtractor
import imgui.ImGui
import net.minecraft.client.Minecraft

import java.util.List

class TestBundlePanel extends EditorPanel {
	public static final TestBundlePanel INSTANCE = new TestBundlePanel()
	private static final String ROOT = "testbundle"
	private static final String TEST_TREE = TB.id("testbundle_interactive").toString()

	protected TestBundlePanel() {
		super(new Builder(Common.id("testbundle"))
				.category(PanelCategory.TOOLS))
	}

	private record Action(String label, String command) {
	}

	private record Group(String title, String command, List<Action> actions) {
	}

	private static final List<Group> GROUPS = List.of(
			new Group("Cutscene", "cutscene", List.of(
					new Action("Start", "start"),
					new Action("To Waypoint", "waypoint"),
					new Action("Stop", "stop"),
					new Action("List", "list"),
					new Action("Reset All", "resetAll confirm"))),
			new Group("Area", "area", List.of(
					new Action("Start", "start"),
					new Action("Stop", "stop"))),
			new Group("Waypoint", "waypoint", List.of(
					new Action("Create", "create"),
					new Action("Remove", "remove"))),
			new Group("Dialogue", "dialogue", List.of(
					new Action("Create", "create"),
					new Action("Remove", "remove"),
					new Action("Start", "start"),
					new Action("Start Chat", "start " + TEST_TREE + " chat"),
					new Action("Next", "next"),
					new Action("Select 1", "select 1"),
					new Action("End", "end"),
					new Action("List", "list"))),
			new Group("Stage", "stage", List.of(
					new Action("Create", "create"),
					new Action("Complete", "complete"),
					new Action("Remove", "remove")))
	)

	@Override
	void content(ImGraphicsExtractor g) {
		if (!requireWorld()) {
			return
		}

		ImGui.textWrapped("Runs the /" + ROOT + " commands of the Groovy TestBundle.")

		for (Group group : GROUPS) {
			g.section(group.title())

			List<Action> actions = group.actions()
			for (int i = 0; i < actions.size(); i++) {
				Action action = actions.get(i)
				String command = ROOT + " " + group.command() + " " + action.command()

				if (i > 0) {
					ImGui.sameLine()
				}
				if (ImGui.button(action.label() + "##" + command)) {
					run(command)
				}
				if (ImGui.isItemHovered()) {
					ImGui.setTooltip("/" + command)
				}
			}
		}
	}

	private static void run(String command) {
		var connection = Minecraft.getInstance().getConnection()
		if (connection != null) {
			connection.sendCommand(command)
		}
	}
}