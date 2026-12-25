package net.sean.dungeonmod;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/** Every perk there is. Upgrades, GearSets, Uniques, Evolution and Boon point at these by id. */
public final class Perks {
	private static final Map<String, Perk> ALL = new LinkedHashMap<>();

	static {
		// ---- Permanent upgrades ----
		add("giantslayer", "Giantslayer", "sword", "12% more damage to enemies above 80% health.")
				.more((hero, mob, hit) -> full(mob) > 0.8 ? 12 : 0);
		add("finisher", "Finisher", "skull", "15% more damage to enemies below 25% health.")
				.more((hero, mob, hit) -> full(mob) < 0.25 ? 15 : 0);
		add("opening_move", "Opening Move", "target", "25% more damage to an enemy nobody has hurt yet.")
				.more((hero, mob, hit) -> full(mob) >= 1 ? 25 : 0);
		add("steady_stance", "Steady Stance", "eye", "10% more damage after standing still for a second and a half.")
				.more((hero, mob, hit) -> hero.still() >= 30 ? 10 : 0);
		add("rush", "Rush", "boot", "Killing an enemy makes you 15% faster for 3 seconds.")
				.kill(10, slain -> slain.hero().buff("rush", StatBlock.of(Stat.MOVE_SPEED, 15), 60));
		add("quick_wits", "Quick Wits", "clock", "A crit takes half a second off your cooldowns. Once a second.")
				.hit(20, struck -> struck.crit(), struck -> {
					struck.hero().hasten(10);
				});
		add("last_stand", "Last Stand", "shield", "40 Defense while you're below 35% health.")
				.live(hero -> hero.player.getHealth() < hero.player.getMaxHealth() * 0.35F ? StatBlock.of(Stat.DEFENSE, 40) : StatBlock.NONE);
		add("soul_sip", "Soul Sip", "drop", "Killing an enemy with an ability gives back 12 mana. Twice a second at most.")
				.kill(10, slain -> slain.byAbility(), slain -> {
					slain.hero().gainMana(12);
				});
		add("kind_hands", "Kind Hands", "heart", "Healing or shielding a teammate gives them 15 Defense for 5 seconds.")
				.help(20, helped -> helped.target() != helped.hero().player, helped -> {
					Hero.of(helped.target()).buff("kind_hands", StatBlock.of(Stat.DEFENSE, 15), 100);
				});
		add("lingering_flames", "Lingering Flames", "flame", "Your burns last half again as long.").lasts(Status.BURN, 0.5);
		add("stoke", "Stoke", "flame", "10% more damage to burning enemies.")
				.more((hero, mob, hit) -> Status.has(mob, Status.BURN) ? 10 : 0);
		add("cold_snap", "Cold Snap", "frost", "12% more damage to chilled, frozen or soaked enemies.")
				.more((hero, mob, hit) -> Status.has(mob, Status.CHILL) || Status.has(mob, Status.FREEZE) || Status.has(mob, Status.SOAKED) ? 12 : 0);
		add("deep_roots", "Deep Roots", "leaf", "Your poison and roots last 40% longer.").lasts(Status.POISON, 0.4).lasts(Status.ROOT, 0.4);
		add("far_arc", "Far Arc", "zap", "Your lightning jumps to one more enemy.").jumps(1);
		add("grave_debt", "Grave Debt", "skull", "Dark magic on a cursed enemy heals you for 1% of your health. Once a second.")
				.hit(20, struck -> struck.hit().school == School.DARK && struck.hit().kind == Formulas.Kind.MAGIC && Status.has(struck.mob(), Status.CURSED), struck -> {
					struck.hero().restore(0.01F);
				});
		add("second_skin", "Second Skin", "shield", "Dropping below 30% health gives you a shield for a quarter of it. Once a minute.")
				.hurt(1200, hero -> hero.player.getHealth() < hero.player.getMaxHealth() * 0.3F, (hero, amount) -> {
					hero.shield(hero.stats().get(Stat.MAX_HEALTH) * 0.25F, 160);
					hero.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.6F, 1.7F);
				});
		add("borrowed_time", "Borrowed Time", "clock", "One in ten abilities is ready again right away. Once every 8 seconds at most.")
				.cast(160, (hero, ability) -> ability != null && !ability.ultimate() && chance(hero, 0.1), (hero, ability) -> {
					hero.refund(ability);
					hero.sound(SoundEvents.BELL_RESONATE, 0.5F, 1.8F);
				});
		add("event_horizon", "Event Horizon", "zone", "Every 5 seconds a crit drags everyone nearby toward your target.")
				.hit(100, struck -> struck.crit(), struck -> {
					pull(struck.hero(), struck.mob().position(), 6, 0.7);
				});
		add("thunderstep", "Thunderstep", "zap", "Killing an enemy sends lightning into another one nearby. Once every 2 seconds.")
				.kill(40, slain -> Spell.around(slain.hero().world(), slain.mob().position(), 8).stream().filter(mob -> mob != slain.mob()).findFirst().ifPresent(mob -> {
					Spell.zap(slain.hero().world(), slain.mob().getBoundingBox().getCenter(), mob.getBoundingBox().getCenter(), School.STORM.color);
					Combat.hit(slain.hero(), mob, Hit.magic(School.STORM, 1).proc());
				}));
		add("phoenix", "Phoenix", "flame", "Dropping below 15% health heals you for a third and sets everyone around you on fire. Once every 3 minutes.")
				.hurt(3600, hero -> hero.player.getHealth() < hero.player.getMaxHealth() * 0.15F, (hero, amount) -> {
					hero.restore(0.33F);
					burst(hero, hero.player.position(), 5, 2, School.FIRE, Status.BURN, 100);
					hero.sound(SoundEvents.TOTEM_USE, 0.7F, 1.3F);
				});

		// ---- Sets ----
		add("grave_vigil", "Grave Vigil", "skull", "20% more damage to the undead.")
				.more((hero, mob, hit) -> isUndead(mob) ? 20 : 0);
		add("grave_feast", "Grave Feast", "heart", "Killing something undead heals you for 4% of your health.")
				.kill(5, slain -> isUndead(slain.mob()), slain -> {
					slain.hero().restore(0.04F);
				});
		add("cinder_heart", "Cinder Heart", "flame", "Your burns last 40% longer.").lasts(Status.BURN, 0.4);
		add("eruption", "Eruption", "meteor", "Burning enemies have a 35% chance to erupt when they die.")
				.kill(8, slain -> Status.has(slain.mob(), Status.BURN) && chance(slain.hero(), 0.35), slain -> {
					burst(slain.hero(), slain.mob().position(), 3.5, 1.4, School.FIRE, Status.BURN, 60);
				});
		add("verdant_gift", "Verdant Gift", "leaf", "Healing a teammate keeps healing them for 5 more seconds.")
				.help(40, helped -> helped.target() != helped.hero().player, helped -> {
					regrow(helped.hero(), helped.target(), 5, 0.015F);
				});
		add("astral_echo", "Astral Echo", "rune", "Every third spell also fires a seeking arcane bolt.")
				.cast(0, (hero, ability) -> {
					if (hero.count("astral_echo", 3)) {
						Bolt.from(hero.player).speed(1.2).size(0.35).range(30).homing(0.2).color(School.ARCANE.color)
								.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.magic(School.ARCANE, 0.9).proc())).fire(hero.look());
					}
				});
		add("blood_drum", "Blood Drum", "sword", "Killing an enemy makes you attack 12% faster for 4 seconds.")
				.kill(10, slain -> slain.hero().buff("blood_drum", StatBlock.of(Stat.ATTACK_SPEED, 12), 80));

		// ---- Uniques ----
		add("wardens_oath", "Warden's Oath", "shield", "6 Defense for every enemy within 6 blocks, up to 36.")
				.live(hero -> StatBlock.of(Stat.DEFENSE, 6 * Math.min(6, Spell.around(hero.world(), hero.player.position(), 6).size())));
		add("unburied_wrath", "Unburied Wrath", "sword", "Below half health, your swings send a blade of force ahead.")
				.hit(12, struck -> struck.hit().kind == Formulas.Kind.MELEE && struck.hero().player.getHealth() < struck.hero().player.getMaxHealth() * 0.5F, struck -> {
					Hero hero = struck.hero();
					hero.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1, 0.5F);
					Bolt.from(hero.player).speed(1.4).size(0.9).range(14).pierce(5).color(0xD9DEE8).trail(ParticleTypes.SWEEP_ATTACK)
							.onHit((mob, far) -> Combat.hit(hero, (Mob) mob, Hit.melee(0.8).proc())).fire(hero.ahead());
				});
		add("heartwood", "Heartwood", "leaf", "Standing still for 2 seconds grows a shield of 8% of your health.")
				.live(hero -> {
					if (hero.still() > 0 && hero.still() % 40 < 5 && hero.still() >= 40) {
						hero.shield(hero.stats().get(Stat.MAX_HEALTH) * 0.08F, 100);
					}
					return StatBlock.NONE;
				});
		add("widows_grip", "Widow's Grip", "target", "Hits have a 20% chance to chain an enemy to the floor for 2 seconds.")
				.hit(20, struck -> chance(struck.hero(), 0.2), struck -> {
					Status.put(struck.mob(), Status.ROOT, 40, 1, 0, struck.hero());
				});
		add("twin_bond", "Twin Bond", "heart", "Near a teammate: 10% more damage. Alone: 25 Defense.")
				.live(hero -> Spell.allies(hero.world(), hero.player.position(), 10).size() > 1 ? StatBlock.of(Stat.DAMAGE, 10) : StatBlock.of(Stat.DEFENSE, 25));
		add("magisters_eye", "Magister's Eye", "eye", "Using your ultimate makes every other ability ready again.")
				.cast(100, (hero, ability) -> ability != null && ability.ultimate(), (hero, ability) -> hero.hasten(9999));
		add("broken_crest", "Broken Crest", "shield", "Whoever hits you is weakened for 3 seconds. Once every 6 seconds.")
				.hurt(120, hero -> hero.player.getLastHurtByMob() != null, (hero, amount) -> Status.put(hero.player.getLastHurtByMob(), Status.WEAK, 60, 1, 0, hero));
		add("gatebreaker", "Gatebreaker", "worldbreaker", "Hits on an enemy above 90% health stun it.")
				.hit(10, struck -> full(struck.mob()) > 0.6 && struck.damage() / Formulas.SHOWN + struck.mob().getHealth() > struck.mob().getMaxHealth() * 0.9F, struck -> {
					Status.put(struck.mob(), Status.STUN, 30, 1, 0, struck.hero());
				});

		// ---- Evolved weapons ----
		add("splinter", "Splinter", "arrows", "Crits break into two seeking splinters.")
				.hit(8, struck -> struck.crit() && struck.hit().weapon != null, struck -> {
					Hero hero = struck.hero();
					for (Vec3 way : Spell.fan(hero.look(), 2, 70)) {
						Bolt.from(hero.player).at(struck.mob().getBoundingBox().getCenter()).speed(1.1).size(0.2).range(14).homing(0.3).color(0xE8F7D0)
								.onHit((mob, far) -> {
									if (mob != struck.mob()) {
										Combat.hit(hero, (Mob) mob, Hit.projectile(0.4, 0).proc());
									}
								}).fire(way);
					}
				});
		add("patience", "Hunter's Patience", "shield", "Hits from more than 14 blocks away build a small shield.")
				.hit(10, struck -> struck.hero().player.distanceTo(struck.mob()) > 14, struck -> {
					struck.hero().shield(struck.hero().stats().get(Stat.MAX_HEALTH) * 0.08F, 100);
				});
		add("gorefeast", "Gorefeast", "drop", "Every hit makes them bleed.")
				.hit(0, struck -> struck.hit().kind == Formulas.Kind.MELEE, struck -> {
					Status.put(struck.mob(), Status.BLEED, 60, 1, struck.damage() / 14, struck.hero());
				});
		add("bulwark", "Bulwark", "shield", "Every hit gives 4 Defense for 4 seconds, up to 40.")
				.hit(4, struck -> struck.hero().stack("bulwark", 10, StatBlock.of(Stat.DEFENSE, 4), 80));
		add("wellspring", "Wellspring", "drop", "Every fourth cast costs nothing and gives 15 mana.")
				.cast(0, (hero, ability) -> {
					if (hero.count("wellspring", 4)) {
						hero.gainMana(15 + (ability == null ? 0 : Formulas.cost(ability.mana(), hero.stats())));
					}
				});
		add("shockburst", "Shockburst", "zap", "One hit in five bursts and hurts everyone close to it.")
				.hit(10, struck -> chance(struck.hero(), 0.2), struck -> {
					burst(struck.hero(), struck.mob().position(), 3, 0.7, struck.hit().school, null, 0);
				});

		// ---- Run upgrades ----
		add("inferno", "Inferno", "meteor", "Burning enemies explode when they die.")
				.kill(4, slain -> Status.has(slain.mob(), Status.BURN), slain -> {
					burst(slain.hero(), slain.mob().position(), 3.2, 1.2, School.FIRE, Status.BURN, 60);
				});
		add("kindling", "Kindling", "drop", "Killing a burning enemy gives back 10 mana. Twice a second at most.")
				.kill(10, slain -> Status.has(slain.mob(), Status.BURN), slain -> {
					slain.hero().gainMana(10);
				});
		add("fire_touch", "Fire Touch", "flame", "One hit in four sets the enemy on fire.")
				.hit(10, struck -> chance(struck.hero(), 0.25), struck -> {
					Status.put(struck.mob(), Status.BURN, 80, 1, struck.damage() / 12, struck.hero());
				});
		add("shatter", "Shatter", "frost", "Chilled and frozen enemies burst into ice when they die, chilling the rest.")
				.kill(4, slain -> Status.has(slain.mob(), Status.CHILL) || Status.has(slain.mob(), Status.FREEZE), slain -> {
					burst(slain.hero(), slain.mob().position(), 3.2, 1, School.WATER, Status.CHILL, 80);
				});
		add("frost_touch", "Frost Touch", "frost", "One hit in four chills the enemy.")
				.hit(8, struck -> chance(struck.hero(), 0.25), struck -> {
					Status.put(struck.mob(), Status.CHILL, 80, 1, 0, struck.hero());
				});
		add("barbed", "Barbed", "drop", "One weapon hit in four makes the enemy bleed.")
				.hit(8, struck -> struck.hit().kind != Formulas.Kind.MAGIC && chance(struck.hero(), 0.25), struck -> {
					Status.put(struck.mob(), Status.BLEED, 80, 1, struck.damage() / 12, struck.hero());
				});
		add("open_wounds", "Open Wounds", "sword", "15% more damage to bleeding enemies.")
				.more((hero, mob, hit) -> Status.has(mob, Status.BLEED) ? 15 : 0);
		add("red_harvest", "Red Harvest", "heart", "Killing a bleeding enemy heals you for 3% of your health.")
				.kill(6, slain -> Status.has(slain.mob(), Status.BLEED), slain -> {
					slain.hero().restore(0.03F);
				});
		add("static", "Static", "zap", "One hit in five jumps to another enemy as lightning.")
				.hit(10, struck -> chance(struck.hero(), 0.2), struck -> {
					Spell.around(struck.hero().world(), struck.mob().position(), 6).stream().filter(mob -> mob != struck.mob()).findFirst().ifPresent(mob -> {
						Spell.zap(struck.hero().world(), struck.mob().getBoundingBox().getCenter(), mob.getBoundingBox().getCenter(), School.STORM.color);
						Combat.hit(struck.hero(), mob, Hit.magic(School.STORM, 0.6).proc());
					});
				});
	}

	private Perks() {
	}

	private static Perk add(String id, String label, String icon, String description) {
		Perk perk = new Perk(id, label, icon, description);
		ALL.put(id, perk);
		return perk;
	}

	/** Null if there's no such perk, or no id. */
	public static Perk get(String id) {
		return id == null ? null : ALL.get(id);
	}

	public static List<Perk> all() {
		return List.copyOf(ALL.values());
	}

	// ---- Pieces they're made of ----

	static double full(Mob mob) {
		return mob.getHealth() / mob.getMaxHealth();
	}

	static boolean isUndead(LivingEntity mob) {
		return mob.typeHolder().is(EntityTypeTags.UNDEAD);
	}

	static boolean chance(Hero hero, double part) {
		return hero.player.getRandom().nextFloat() < part;
	}

	/** A blast that can't set off other perks. */
	static void burst(Hero hero, Vec3 at, double radius, double strength, School school, Status status, int ticks) {
		hero.world().sendParticles(new DustParticleOptions(school.color, 1.8F), at.x, at.y + 0.8, at.z, 40, radius / 3, 0.5, radius / 3, 0);
		hero.world().sendParticles(ParticleTypes.EXPLOSION, at.x, at.y + 0.6, at.z, 2, 0.5, 0.2, 0.5, 0);
		hero.soundAt(at, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, 0.8F, 1.1F);
		Spell.ripple(hero.world(), at, radius, school.color);
		for (Mob mob : Spell.around(hero.world(), at, radius)) {
			Hit hit = Hit.magic(school, strength).proc().push(Spell.away(at, mob).scale(0.3).add(0, 0.2, 0));
			Combat.hit(hero, mob, status == null ? hit : hit.with(status, ticks));
		}
	}

	static void pull(Hero hero, Vec3 to, double radius, double speed) {
		Spell.ripple(hero.world(), to, radius, School.GRAVITY.color);
		for (Mob mob : Spell.around(hero.world(), to, radius)) {
			Spell.drag(mob, to, speed);
		}
	}

	/** Heals a part of someone's health every second. */
	static void regrow(Hero hero, ServerPlayer target, int seconds, float part) {
		hero.repeat(seconds * 20, tick -> {
			if (tick % 20 == 19 && target.isAlive() && !Downed.is(target)) {
				Hero.of(target).receive(target.getMaxHealth() * part, hero);
				hero.world().sendParticles(ParticleTypes.HAPPY_VILLAGER, target.getX(), target.getY() + 1, target.getZ(), 3, 0.3, 0.5, 0.3, 0);
			}
		});
	}
}
