package net.sean.dungeonmod;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;

/**
 * What happens when one school of magic meets what another one left behind. Every one of these uses up the status it needs,
 * so mixing schools pays off without piling up.
 */
public final class Reactions {
	private static final float CONDUCT = 0.45F, WILDFIRE = 0.8F, SPREAD = 4;

	private Reactions() {
	}

	/** After a spell hits. */
	static void check(Hero hero, Mob mob, Hit hit, float damage) {
		RoomModifier.spell(hero, mob, hit);
		switch (hit.school) {
			case STORM -> {
				if (Status.has(mob, Status.SOAKED)) { // water carries it to everyone close by
					Status.end(mob, Status.SOAKED);
					say(hero, mob, SoundEvents.TRIDENT_THUNDER.value(), School.STORM);
					Spell.around(hero.world(), mob.position(), 6).stream().filter(other -> other != mob).limit(3).forEach(other -> {
						Spell.zap(hero.world(), mob.getBoundingBox().getCenter(), other.getBoundingBox().getCenter(), School.STORM.color);
						Combat.hit(hero, other, Hit.magic(School.STORM, hit.strength * CONDUCT).proc());
					});
					Status.put(mob, Status.STUN, 14, 1, 0, hero);
				}
			}
			case FIRE -> {
				if (Status.has(mob, Status.ROOT) || Status.has(mob, Status.POISON)) { // plants burn
					Status.end(mob, Status.ROOT);
					Status.end(mob, Status.POISON);
					say(hero, mob, SoundEvents.FIRECHARGE_USE, School.FIRE);
					Perks.burst(hero, mob.position(), SPREAD, WILDFIRE, School.FIRE, Status.BURN, 60);
				}
			}
			case WATER -> {
				if (hit.status == Status.SOAKED && Status.has(mob, Status.POISON)) { // washes the venom over everyone else
					say(hero, mob, SoundEvents.GENERIC_SPLASH, School.WATER);
					for (Mob other : Spell.around(hero.world(), mob.position(), SPREAD)) {
						Status.put(other, Status.POISON, 60, 1, damage / 20, hero);
					}
				}
			}
			case DARK -> {
				if (Status.has(mob, Status.POISON)) { // rot
					Status.end(mob, Status.POISON);
					say(hero, mob, SoundEvents.SOUL_ESCAPE.value(), School.DARK);
					for (Mob other : Spell.around(hero.world(), mob.position(), SPREAD)) {
						Status.put(other, Status.CURSED, 100, 1, 0, hero);
					}
				}
			}
			case NATURE -> {
				if (Status.has(mob, Status.SOAKED)) { // it grows
					Status.end(mob, Status.SOAKED);
					say(hero, mob, SoundEvents.BONE_MEAL_USE, School.NATURE);
					Status.put(mob, Status.ROOT, 40, 1, 0, hero);
				}
			}
			default -> {
			}
		}
	}

	private static void say(Hero hero, Mob mob, net.minecraft.sounds.SoundEvent sound, School school) {
		hero.soundAt(mob.position(), sound, 0.7F, 1.3F);
		Spell.ripple(hero.world(), mob.position(), 1.6, school.color);
	}
}
