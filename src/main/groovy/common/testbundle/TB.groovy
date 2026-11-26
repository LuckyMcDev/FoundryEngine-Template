package common.testbundle

import com.mojang.logging.LogUtils
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory

final class TB {
	static final String BUNDLE_ID = "testbundle"
	public static final Logger LOGGER = LoggerFactory.getLogger("TestBundle")

	private TB() {}

	static void log(String message, Object[] args) {
		LOGGER.info(message, args)
	}

	static void logE(String message, Object[] args) {
		LOGGER.error(message, args)
	}

	static void logD(String message, Object[] args) {
		LOGGER.debug(message, args)
	}

	static Identifier id(String path) {
		Identifier.fromNamespaceAndPath(BUNDLE_ID, path)
	}

	static void check(String feature, Closure<?> testCase) {
		try {
			testCase.call()
			log("[TestBundle] PASS: {}", [feature] as Object[])
		} catch (AssertionError failure) {
			logE("[TestBundle] FAIL: {} - {}", [feature, failure.message, failure] as Object[])
		} catch (Exception failure) {
			logE("[TestBundle] FAIL: {} - {}", [feature, failure.message, failure] as Object[])
		}
	}

	static void unloaded(String feature) {
		log("[TestBundle] UNLOADED: {}", [feature] as Object[])
	}

	static void skip(String feature, String reason) {
		log("[TestBundle] SKIP: {} - {}", [feature, reason] as Object[])
	}
}
