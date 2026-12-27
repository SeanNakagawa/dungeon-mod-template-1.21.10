package net.sean.dungeonmod.test;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;

/** Runs all of them even when one goes wrong, and says what did at the end. */
public class AllTests implements FabricClientGameTest {
	@Override
	public void runTest(ClientGameTestContext context) {
		List<String> problems = new ArrayList<>();
		boolean latest = "new".equals(System.getenv("DUNGEON_TESTS")); // only what was added last, for trying things out
		for (FabricClientGameTest test : latest ? List.<FabricClientGameTest>of(new FinaleTest()) : List.of(new FinaleTest(), new DummyTest(), new SpellTest(), new PlaythroughTest(), new ExpansionTest(), new SystemsTest(), new MarksmanTest(), new WeaponsTest(), new ArmsTest(), new BeastTest())) {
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
