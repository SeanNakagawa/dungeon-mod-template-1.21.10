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
		for (FabricClientGameTest test : List.of(new AureliaTest(), new EliasTest(), new FinaleTest(), new DummyTest(), new DecorTest(), new SpellTest(), new PlaythroughTest(), new ExpansionTest(), new SystemsTest(), new MarksmanTest(), new WeaponsTest(), new ArmsTest(), new AssassinTest(), new AssaultsTest(), new VanguardTest(), new BulwarkTest(), new BeastTest())) {
			String name = test.getClass().getSimpleName(), asked = String.valueOf(System.getenv("DUNGEON_TESTS"));
			if (asked.contains("[only ") && !asked.contains(name)) {
				continue;
			}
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
