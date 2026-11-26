package common.testbundle.command

import com.mojang.brigadier.builder.LiteralArgumentBuilder
import de.luckymcdev.foundryengine.event.common.CommandEvents
import net.minecraft.commands.CommandSourceStack
import net.minecraft.commands.Commands
import net.minecraft.network.chat.Component
import net.minecraft.server.permissions.Permissions

final class TestBundleCommands {
	private TestBundleCommands() {}

	static void registerSubcommand(LiteralArgumentBuilder<CommandSourceStack> subcommand) {
		CommandEvents.register { event ->
			event.dispatcher.register(
					Commands.literal("testbundle")
							.requires { source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER) }
							.then(subcommand))
		}
	}

	static boolean ensureEnabled(CommandSourceStack source, boolean enabled, String module) {
		if (!enabled) {
			fail(source, "FoundryEngine " + module + " module is disabled")
		}
		enabled
	}

	static int fail(CommandSourceStack source, String message) {
		source.sendFailure(Component.literal(message))
		0
	}

	static void success(CommandSourceStack source, String message) {
		source.sendSuccess(() -> Component.literal(message), false)
	}
}