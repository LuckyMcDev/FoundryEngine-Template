package server.testbundle

import common.testbundle.TB
import de.luckymcdev.foundryengine.game.common.GameData
import de.luckymcdev.foundryengine.game.common.GameSession
import de.luckymcdev.foundryengine.game.common.SimpleState
import de.luckymcdev.foundryengine.script.common.BundleEntrypoint

class GameSessionFeatureTest implements BundleEntrypoint {
	@Override
	void onLoad() {
		TB.check("game session state and persistent data accessors") {
			def id = TB.id("session_smoke_test")
			def data = new GameData(id)
			data.putBoolean("ready", true)
			data.putDouble("progress", 0.75d)
			data.putInt("round", 3)
			data.putString("result", "pending")
			def session = new GameSession(id, data).publicState(SimpleState.PLAYING)

			assert session.id() == id
			assert session.publicState() == SimpleState.PLAYING
			assert data.getBoolean("ready")
			assert data.getDouble("progress") == 0.75d
			assert data.getInt("round") == 3
			assert data.getString("result") == "pending"
		}
	}

	@Override
	void onUnload() {
		TB.unloaded("game sessions")
	}
}
