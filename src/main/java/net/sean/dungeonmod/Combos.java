package net.sean.dungeonmod;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiPredicate;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Two ultimates that become one. You look at a teammate whose ultimate goes with yours and press the ultimate key, and they
 * look back and press theirs before time runs out. Until both have, nobody loses anything.
 *
 * To add one: a line in ALL, with which two ultimates it's for and what happens. The rest doesn't need to know.
 */
public final class Combos {
	/** Who started it and who joined, in the order the pair says. */
	public interface Effect {
		void go(Hero first, Hero second);
	}

	/** fits gets the two ultimates' ids. It's tried both ways around. */
	public record Combo(String id, String name, String description, int color, BiPredicate<String, String> fits, Effect effect) {
	}

	private static Combo pair(String id, String name, int color, String one, String two, String description, Effect effect) {
		return new Combo(id, name, description, color, (a, b) -> a.equals(one) && b.equals(two), effect);
	}

	public static final List<Combo> ALL = List.of(
			pair("cataclysm", "Cataclysm", 0xFF7A2A, "worldbreaker", "starfall", "The ground breaks and the sky falls on the same spot.", (breaker, caller) -> {
				Vec3 at = Spell.aimedGround(breaker, 20);
				blast(breaker, at, 7, 5, School.FIRE, 30);
				for (int i = 0; i < 14; i++) {
					double turn = i * 2.4, far = Math.sqrt(i / 14.0) * 9;
					Vec3 star = at.add(Math.cos(turn) * far, 0, Math.sin(turn) * far);
					caller.after(34 + i * 3, () -> blast(caller, star, 3.2, 2.2, School.FIRE, 8));
				}
			}),
			pair("burning_rain", "Burning Rain", 0xFFB43C, "arrow_storm", "starfall", "Every arrow comes down on fire.", (archer, caller) -> {
				Vec3 at = Spell.aimedGround(archer, 30);
				Spell.zone(archer, at, 8, 120, 8, 0xFFB43C, pulse -> {
					archer.world().sendParticles(ParticleTypes.FLAME, at.x, at.y + 4, at.z, 60, 3.5, 2, 3.5, 0.05);
					for (Mob mob : Spell.around(archer.world(), at, 8)) {
						Combat.hit(pulse % 2 == 0 ? archer : caller, mob, Hit.projectile(1.1, 20).with(Status.BURN, 80));
					}
				});
			}),
			pair("red_hunt", "Red Hunt", 0xE8402C, "endless_rage", "dead_calm", "Both of you get both.", (rage, calm) -> {
				for (Hero hero : List.of(rage, calm)) {
					hero.buff("red_hunt", StatBlock.of(Stat.DAMAGE, 50, Stat.ATTACK_SPEED, 50, Stat.CRIT_CHANCE, 60, Stat.LIFESTEAL, 8, Stat.MOVE_SPEED, 20), 220);
					Spell.ripple(hero.world(), hero.player.position(), 4, 0xE8402C);
					hero.sound(SoundEvents.RAVAGER_ROAR, 1, 1);
				}
			}),
			// Works for any class: two of the same.
			new Combo("resonance", "Resonance", "The same ultimate twice shakes everything around both of you, and shields everyone.", 0xB79CFF, String::equals, (one, two) -> {
				for (Hero hero : List.of(one, two)) {
					blast(hero, hero.player.position(), 9, 4, School.ARCANE, 1);
					for (ServerPlayer ally : Spell.allies(hero.world(), hero.player.position(), 14)) {
						hero.ward(ally, 80, 200);
					}
				}
			}));

	private static void blast(Hero hero, Vec3 at, double radius, double strength, School school, int wait) {
		Net.mark(hero.world(), Area.circle(at.x, at.z, radius), at.y, Math.max(2, wait), school.color, true);
		hero.after(wait, () -> {
			hero.world().sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, radius > 5 ? 3 : 1, radius / 4, 0, radius / 4, 0);
			hero.soundAt(at, SoundEvents.GENERIC_EXPLODE.value(), 1.5F, 0.7F);
			Abilities.groundBurst(hero.world(), at, radius, 50);
			for (Mob mob : Spell.around(hero.world(), at, radius)) {
				Combat.hit(hero, mob, Hit.magic(school, strength).push(Spell.away(at, mob).scale(0.4).add(0, 0.6, 0)).with(Status.EXPOSED, 100));
			}
		});
	}

	private record Invite(UUID from, UUID to, Combo combo, int until) {
	}

	private static final Map<UUID, Invite> INVITES = new HashMap<>();
	private static int now;

	private Combos() {
	}

	static void clearAll() {
		INVITES.clear();
	}

	public static Combo byId(String id) {
		return ALL.stream().filter(combo -> combo.id.equals(id)).findFirst().orElse(null);
	}

	/** The first one these two ultimates make, or null. */
	public static Combo of(String mine, String theirs) {
		return ALL.stream().filter(combo -> combo.fits.test(mine, theirs) || combo.fits.test(theirs, mine)).findFirst().orElse(null);
	}

	private static String ultimate(Hero hero) {
		return hero.equipped(Slot.ULTIMATE).id();
	}

	private static boolean isReady(ServerPlayer player) {
		return Dungeon.isFighting(player) && !Downed.is(player) && player.isAlive() && !player.isSpectator() && Hero.of(player).ultimate() >= 100;
	}

	/** The teammate they're looking at, if the two of them could do something together right now. */
	static ServerPlayer partner(Hero hero) {
		if (!isReady(hero.player)) {
			return null;
		}
		return Aim.find(hero.player, Aim.Side.ALLY, Config.get().combos.range) instanceof ServerPlayer other && isReady(other)
				&& of(ultimate(hero), ultimate(Hero.of(other))) != null ? other : null;
	}

	/** The ultimate key. Returns true if it was for a combo, so it doesn't also set off their own. */
	static boolean press(Hero hero) {
		ServerPlayer other = partner(hero);
		if (other == null) {
			return false;
		}
		Combo combo = of(ultimate(hero), ultimate(Hero.of(other)));
		Invite theirs = INVITES.get(other.getUUID());
		if (theirs != null && theirs.to.equals(hero.player.getUUID()) && theirs.combo == combo && now < theirs.until) {
			INVITES.remove(other.getUUID());
			INVITES.remove(hero.player.getUUID());
			Hero first = Hero.of(other);
			boolean straight = combo.fits.test(ultimate(first), ultimate(hero));
			first.spendUltimate();
			hero.spendUltimate();
			for (ServerPlayer player : Dungeon.fighters(hero.world())) {
				Net.tell(player, "notice", combo.name + "|" + other.getName().getString() + " and " + hero.player.getName().getString() + "|" + combo.color);
			}
			first.play(Move.RAGE);
			hero.play(Move.RAGE);
			hero.sound(SoundEvents.BEACON_POWER_SELECT, 1.5F, 0.8F);
			combo.effect.go(straight ? first : hero, straight ? hero : first);
			return true;
		}
		if (!INVITES.containsKey(hero.player.getUUID())) {
			INVITES.put(hero.player.getUUID(), new Invite(hero.player.getUUID(), other.getUUID(), combo, now + (int) (Config.get().combos.seconds * 20)));
			hero.sound(SoundEvents.BEACON_ACTIVATE, 0.8F, 1.6F);
			Hero.of(other).sound(SoundEvents.BEACON_ACTIVATE, 0.8F, 1.6F);
			other.sendOverlayMessage(net.minecraft.network.chat.Component.literal(hero.player.getName().getString() + " wants to combine ultimates. Look at them and press the ultimate key"));
		}
		return true;
	}

	static void tick() {
		now++;
		INVITES.values().removeIf(invite -> now >= invite.until);
	}

	/** COMBO is which one plus 1, COMBO_WITH the teammate's entity, and COMBO_LEFT the ticks left when one of them already pressed. */
	static void fillStatus(Hero hero, Integer[] values) {
		ServerPlayer other = partner(hero);
		if (other == null) {
			return;
		}
		values[Net.Field.COMBO.ordinal()] = 1 + ALL.indexOf(of(ultimate(hero), ultimate(Hero.of(other))));
		values[Net.Field.COMBO_WITH.ordinal()] = other.getId();
		Invite mine = INVITES.get(hero.player.getUUID()), theirs = INVITES.get(other.getUUID());
		if (mine != null) {
			values[Net.Field.COMBO_LEFT.ordinal()] = -(mine.until - now); // below zero while waiting for them
		} else if (theirs != null && theirs.to.equals(hero.player.getUUID())) {
			values[Net.Field.COMBO_LEFT.ordinal()] = theirs.until - now;
		}
	}
}
