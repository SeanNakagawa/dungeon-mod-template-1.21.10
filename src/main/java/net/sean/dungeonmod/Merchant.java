package net.sean.dungeonmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;

/**
 * Buying upgrades. The one in town always has everything meant for town. The ones in dungeons have a few things picked for each
 * player, never something they own already, and also sell upgrades for just that run. Everything is checked here again when
 * someone buys, whatever their screen says.
 */
public final class Merchant {
	private static final Gson GSON = new Gson();

	/** What a shop's screen shows. */
	public static final class Stock {
		public String title = "";
		public int npc;
		/** Permanent upgrades by id, and upgrades for this run by id, with their prices. */
		public Map<String, Integer> upgrades = new java.util.LinkedHashMap<>(), run = new java.util.LinkedHashMap<>();
	}

	/** By the merchant's entity number and the player. Gone when the run is. */
	private static final Map<String, Stock> STOCKS = new HashMap<>();

	private Merchant() {
	}

	static void clearAll() {
		STOCKS.clear();
	}

	private static Stock stock(Hero hero, Entity entity) {
		Npc npc = Npc.of(entity);
		if (npc == Npc.MERCHANT) {
			Stock stock = new Stock();
			stock.title = npc.label;
			stock.npc = entity.getId();
			Upgrade.ALL.stream().filter(upgrade -> upgrade.where() == Upgrade.Where.TOWN).forEach(upgrade -> stock.upgrades.put(upgrade.id(), upgrade.price()));
			return stock;
		}
		return STOCKS.computeIfAbsent(entity.getId() + ":" + hero.player.getUUID(), key -> {
			Config.Merchants config = Config.get().merchants;
			Stock stock = new Stock();
			stock.title = npc.label;
			stock.npc = entity.getId();
			float cut = npc == Npc.HERMIT ? 0.75F : 1; // he's glad about the company
			int floor = Hero.unlocked(hero.player);
			List<Upgrade> open = new ArrayList<>(Upgrade.ALL.stream().filter(upgrade -> upgrade.where() == Upgrade.Where.DUNGEON
					&& !hero.progress.owned.contains(upgrade.id()) && upgrade.locked(hero.progress, floor) == null).toList());
			Collections.shuffle(open, new java.util.Random(hero.player.getRandom().nextLong()));
			// Rare ones are only here some of the time.
			open.removeIf(upgrade -> upgrade.rarity().ordinal() >= Rarity.LEGENDARY.ordinal() && hero.player.getRandom().nextFloat() < 0.6F);
			open.stream().limit((config.dungeonStock + 1) / 2).forEach(upgrade -> stock.upgrades.put(upgrade.id(), Math.round(upgrade.price() * cut)));
			for (Boon boon : Boon.offer(hero, false, hero.player.getRandom())) {
				if (stock.upgrades.size() + stock.run.size() < config.dungeonStock) {
					stock.run.put(boon.id(), Math.round(config.runPrices[boon.rarity().ordinal()] * (1 + (Dungeon.floor() - 1) * 0.15F) * cut));
				}
			}
			return stock;
		});
	}

	static void open(Hero hero, Entity entity) {
		Net.tell(hero.player, "shop", GSON.toJson(stock(hero, entity)));
	}

	/** which is the merchant's number, then up or run, then what: 41:up:rush */
	static void buy(Hero hero, String which) {
		String[] parts = which.split(":");
		if (parts.length != 3 || !parts[0].matches("\\d{1,9}")) {
			return;
		}
		Entity entity = hero.world().getEntity(Integer.parseInt(parts[0]));
		if (entity == null || Npc.of(entity) == null || Npc.of(entity) == Npc.SMITH || Npc.of(entity) == Npc.KEEPER || entity.distanceTo(hero.player) > 9) {
			return;
		}
		Stock stock = stock(hero, entity);
		boolean forever = parts[1].equals("up");
		Integer price = (forever ? stock.upgrades : stock.run).get(parts[2]);
		if (price == null) {
			return;
		}
		if (Hero.coins(hero.player) < price) {
			no(hero, "Not enough coins");
			return;
		}
		if (forever) {
			Upgrade upgrade = Upgrade.byId(parts[2]);
			String locked = upgrade.locked(hero.progress, Hero.unlocked(hero.player));
			if (locked != null) {
				no(hero, locked);
				return;
			}
			if (!hero.progress.own(upgrade.id())) {
				no(hero, "You already have that");
				return;
			}
			Net.tell(hero.player, "notice", upgrade.name() + "|Yours for good. Equip it with the character key in town|" + upgrade.rarity().color);
		} else {
			if (!Dungeon.isFighting(hero.player)) {
				return;
			}
			stock.run.remove(parts[2]);
			hero.addBoon(Boon.byId(parts[2]));
		}
		Hero.addCoins(hero.player, -price);
		hero.save();
		hero.sound(SoundEvents.PLAYER_LEVELUP, 0.5F, 1.6F);
		hero.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1, 1.2F);
		open(hero, entity);
	}

	private static void no(Hero hero, String why) {
		hero.player.sendOverlayMessage(Component.literal(why));
		hero.sound(SoundEvents.VILLAGER_NO, 0.7F, 1);
	}
}
