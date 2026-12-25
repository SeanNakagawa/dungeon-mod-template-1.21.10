package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Things worth coins. They're only for show: walking over one adds its worth to your balance. */
public final class Riches {
	public record Piece(Item item, int worth) {
	}

	private static final int MOST_PIECES = 14;

	private Riches() {
	}

	/** From most to least valuable. */
	private static List<Piece> pieces() {
		return List.of(new Piece(ModItems.CROWN, 250), new Piece(ModItems.GOLD_BAR, 60), new Piece(ModItems.GEM, 25),
				new Piece(ModItems.COIN_STACK, 5), new Piece(ModItems.COIN, 1));
	}

	public static int worth(ItemStack stack) {
		return pieces().stream().filter(piece -> stack.is(piece.item)).mapToInt(piece -> piece.worth * stack.getCount()).findFirst().orElse(0);
	}

	/** Splits an amount into pieces, so better mobs drop better-looking things. The pieces always add up to the amount. */
	public static List<Piece> split(int amount, RandomSource random) {
		List<Piece> out = new ArrayList<>();
		for (Piece piece : pieces()) {
			while (amount >= piece.worth && out.size() < MOST_PIECES) {
				// Leaves some of it for smaller pieces, for a nicer pile.
				if (piece.worth > 1 && amount < piece.worth * 2 && random.nextInt(3) == 0) {
					break;
				}
				out.add(piece);
				amount -= piece.worth;
			}
		}
		if (amount > 0) {
			out.add(new Piece(ModItems.COIN_STACK, amount));
		}
		return out;
	}
}
