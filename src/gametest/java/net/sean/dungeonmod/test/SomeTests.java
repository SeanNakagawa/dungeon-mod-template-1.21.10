package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** The few that are being worked on. Runs all of them even when one goes wrong, and says what did at the end. */
public class SomeTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		List<String> problems = new ArrayList<>();
		for (FabricClientGameTest test : List.of(new MarksmanTest(), new ArmsTest(), new WeaponsTest())) {
			String name = test.getClass().getSimpleName();
			long from = System.currentTimeMillis();
			try {
				test.runTest(context);
			} catch (AssertionError | RuntimeException problem) {
				problem.printStackTrace();
				problems.add(name + ": " + problem.getMessage());
				System.out.println("PROBLEM in " + name + ": " + problem.getMessage());
			}
			System.out.println("POWER " + name + " took " + (System.currentTimeMillis() - from) / 1000 + "s");
		}
		if (!problems.isEmpty()) {
			throw new AssertionError(String.join("\n", problems));
		}
	}
}
