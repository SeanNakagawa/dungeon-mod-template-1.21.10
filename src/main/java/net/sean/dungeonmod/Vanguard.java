package net.sean.dungeonmod;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Berserker's bruiser: Defiance, which grows with every enemy close by, and defenses that turn the hits they take into one
 * of their own. The first four abilities are here, the big moves in Upheaval and the rest in Bulwark. The server decides everything.
 * client/Energy draws the energy on their arms, client/Force the dust and stone, and client/Barriers walls, plates and blades of air.
 */
public final class Vanguard {
	public static final String GROUNDBREAKER = "groundbreaker", ABSORPTION = "power_absorption", BULLDOZE = "bulldoze", BASTION = "iron_bastion";
	private static final Set<String> OURS = Set.of(GROUNDBREAKER, ABSORPTION, BULLDOZE, BASTION, Upheaval.LANDFALL, Upheaval.SKYBREAKER, Upheaval.SEISMIC, Bulwark.SEVERANCE, Bulwark.COUNTER,
			Bulwark.RAZOR, Bulwark.UNBREAKABLE, Bulwark.WALL, Bulwark.CHALLENGE, Bulwark.RALLY, Bulwark.INTERCEPT);
	/** The skill that turns the bar on, and the choice that opens the branch. */
	public static final String DEFIANCE = "defiance", PATH = "vanguard";

	static final int ORANGE = 0xFF8A2A;
	/** From this much charge on, attacks break stone out of the ground. */
	private static final double STONE = 0.8;

	/** How full their arms are, in steps of 5. Everyone's game knows. */
	private static final AttachmentType<Integer> ENERGY = AttachmentRegistry.create(DungeonMod.id("energy"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));
	/** How far Iron Bastion would reach right now, in tenths of a block. */
	private static final AttachmentType<Integer> BLAST = AttachmentRegistry.create(DungeonMod.id("bastion"),
			builder -> builder.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.all()));

	/** What a Net.Gust shows when it's one of ours, see client/Force. */
	public static final class Show {
		/** BLAST goes out all around the first point, FAN from the first toward the second. SPARKS fly off a point, away from the second. DUST is left behind while running, and PULL is dragged in from all around. */
		public static final int BLAST = 40, FAN = 41, SPARKS = 42, DUST = 43, PULL = 44;
		/** These go to client/Barriers. CUT is a blade of air from the first point to the second. SEVER is the line where a hit would have landed. WALL and STONES are the two walls, by their number, and RIPPLE is something going
		 * through the first one. MARKED is over an enemy that has to fight you, SHINE goes up someone who was rallied, WAVE rolls out low and FLASH is a hit on Intercept. */
		public static final int CUT = 45, SEVER = 46, WALL = 47, RIPPLE = 48, STONES = 49, MARKED = 50, SHINE = 51, WAVE = 52, FLASH = 53;

		private Show() {
		}
	}

	enum Doing { NOTHING, ABSORBING, BULLDOZING, KNEELING, HOVERING, COUNTERING, WARDING }

	private final Hero hero;
	final Upheaval upheaval;
	public final Bulwark guards;
	int now;

	private boolean learned;
	private int enemies, steps, held; // held is when a step last had a reason to be there
	private float charge; // percent
	private int gained;
	private final Set<Mob> struck = new HashSet<>(); // by the swing that's spending the charge right now
	private boolean spending;

	private Doing doing = Doing.NOTHING;
	private int began, stuck;
	int turn; // goes up with every new move, so that nothing left over from an old one still happens
	private boolean leaving; // the last moments of Iron Bastion
	private float meter; // Iron Bastion's own, percent
	private Vec3 last = Vec3.ZERO;
	private Vec3 headed = Vec3.ZERO; // the last way they walked, and when
	private int headedAt = -999;
	private final Set<Mob> run = new HashSet<>();

	Vanguard(Hero hero) {
		this.hero = hero;
		upheaval = new Upheaval(hero, this);
		guards = new Bulwark(hero, this);
	}

	private static Config.Vanguard config() {
		return Config.get().vanguard;
	}

	public static void register() {
		Bulwark.register(); // and this class itself, which registers the attachments
	}

	/** Works on both sides. */
	public static int energy(Player player) {
		return player.getAttachedOrElse(ENERGY, 0);
	}

	/** Works on both sides. Blocks around them that Iron Bastion would hit, or 0. */
	public static float blast(Player player) {
		return player.getAttachedOrElse(BLAST, 0) / 10F;
	}

	static void abilities() {
		Config.Vanguard c = config();
		Abilities.add(Ability.of(GROUNDBREAKER, "Groundbreaker", "groundbreaker", ORANGE, 0, c.groundCooldown, "A big leap the way you're moving, and both fists into the ground where you land. Standing still it's a stomp instead, which hits farther and throws small enemies off balance.", hero -> hero.vanguard.groundbreaker()));
		Abilities.explain(GROUNDBREAKER, null, "Leap: 9 blocks far, over gaps and low walls, hits 3.5 blocks around you", "Stomp: hits 4.5 blocks around you and stops small enemies' attacks", "Big enemies only take the damage");
		Abilities.add(Ability.of(ABSORPTION, "Power Absorption", "power_absorption", ORANGE, 0, c.absorbCooldown, "Put up both arms and take the hits from the front. What you stop charges your next weapon hit. Press again to lower them.", hero -> hero.vanguard.absorb()));
		Abilities.explain(ABSORPTION, null, "Up to 5 seconds", "Stops 55% of hits from the front, but you're slow and can't attack", "Stopping 40% of your health is a full charge", "Full charge: your next hit does 2.5 times as much on top, reaches 2 blocks farther and throws them", "The charge lasts 6 seconds");
		Abilities.add(Ability.of(BULLDOZE, "Bulldoze", "bulldoze", ORANGE, 0, c.bullCooldown, "Run straight through them for 2 seconds. A and D steer. It ends in a blow to everyone around you, harder for each enemy you ran into.", hero -> hero.vanguard.bulldoze()));
		Abilities.explain(BULLDOZE, null, "About 18 blocks, with 30% less damage taken", "Each enemy is hit once and shoved aside", "The blow at the end hits 5 blocks around you", "A wall, a miniboss or a boss stops you early", "You stop before a drop");
		Abilities.add(Ability.of(BASTION, "Iron Bastion", "iron_bastion", ORANGE, 0, c.bastionCooldown, "Go down on one knee and let them hit you. Everything you take goes back out in one blast. Press again to let go early.", hero -> hero.vanguard.bastion()));
		Abilities.explain(BASTION, null, "Up to 4 seconds, 70% less damage from every side, and nothing moves you", "Heals 3% of your health a second while enemies are close", "The blast grows from 4 to 7 blocks and from 0.8 to 4 times a normal hit", "The blue circle shows how far it goes right now");
		Upheaval.abilities();
		Bulwark.abilities();
	}

	// ---- Defiance ----

	private boolean isOn() {
		Progress.Track track = hero.progress.track();
		return hero.heroClass() == HeroClass.BERSERKER && track.nodes.getOrDefault(DEFIANCE, 0) > 0 && !track.off.contains(DEFIANCE);
	}

	/** Learned, and switched on. */
	public boolean isLearned() {
		return learned;
	}

	/** 0 to 6. */
	public int steps() {
		return steps;
	}

	/** How many it counts right now. Big ones count for more. */
	public int enemies() {
		return enemies;
	}

	int count() {
		int all = 0;
		for (Mob mob : hero.assassin.near(hero.player.position(), config().range)) {
			Foe foe = Foe.of(mob);
			if ((foe == null || foe.isAwake()) && hero.assassin.sees(hero.player.position(), mob)) {
				all += Dungeon.isMini(mob) ? 3 : Brain.isSteady(mob) && !(mob instanceof Dummy) ? 4 : 1;
			}
		}
		return all;
	}

	private void defy() {
		boolean before = learned;
		learned = isOn();
		if (now % 4 == 0 || learned != before) {
			enemies = learned || doing == Doing.KNEELING ? count() : 0;
		}
		int wanted = learned ? Math.min(config().most, enemies) : 0;
		if (!learned) {
			steps = 0;
		} else if (wanted >= steps) {
			if (wanted == config().most && steps < wanted) {
				hero.sound(Sounds.THUD, 0.4F, 1.3F);
			}
			steps = wanted;
			held = now;
		} else if (now - held >= config().hold) {
			steps--;
			held = now - config().hold + config().drop;
		}
	}

	/** Percent of extra melee damage. */
	public float damage() {
		return steps * config().damageEach;
	}

	/** Percent less damage taken from Defiance alone. */
	public float guard() {
		return steps * config().guardEach;
	}

	float more(Hit hit) {
		return hit.kind == Formulas.Kind.MELEE ? damage() + guards.rallied() : 0;
	}

	// ---- Getting hit ----

	/** Arms up or on one knee, which allows for less damage than anything else. */
	boolean isBlocking() {
		return doing == Doing.ABSORBING || doing == Doing.KNEELING || doing == Doing.COUNTERING || doing == Doing.WARDING;
	}

	/** Nothing pushes them. */
	boolean isRooted() {
		return doing == Doing.KNEELING;
	}

	private boolean isInFront(DamageSource source, double wide) {
		Vec3 from = source.getEntity() != null ? source.getEntity().position() : source.getSourcePosition();
		if (from == null) {
			return false;
		}
		Vec3 to = new Vec3(from.x - hero.player.getX(), 0, from.z - hero.player.getZ());
		return to.lengthSqr() < 0.01 || Math.toDegrees(Math.acos(Math.max(-1, Math.min(1, to.normalize().dot(hero.ahead()))))) <= wide / 2;
	}

	/** Percent this hit loses to what they're doing. It's added to everything else that makes hits smaller. */
	float blocks(DamageSource source) {
		return switch (doing) {
			case ABSORBING -> isInFront(source, config().absorbWidth) ? config().absorbBlocks : 0;
			case COUNTERING -> isInFront(source, config().counterWidth) ? config().counterBlocks : 0;
			case WARDING -> isInFront(source, config().razorWidth) ? config().razorBlocks : 0;
			case BULLDOZING -> config().bullGuard;
			case KNEELING -> now - began >= config().bastionDown ? config().bastionBlocks : 0;
			default -> 0;
		};
	}

	/** A hit came in. whole is how big it was after Defense, and stopped how much of that the block took. In game health. Only what an enemy does counts. */
	void took(DamageSource source, float whole, float stopped) {
		if (!(source.getEntity() instanceof Mob mob) || whole <= 0) {
			return;
		}
		float most = hero.player.getMaxHealth();
		Vec3 body = hero.player.position().add(0, 1.15, 0), out = Spell.away(body, mob);
		if (doing == Doing.ABSORBING && stopped > 0) {
			charge = Math.min(100, charge + stopped / most * 100 / config().absorbFull);
			gained = now;
			show(Show.SPARKS, 0.6F + charge / 100, 0, body.add(hero.ahead().scale(0.6)), body);
			hero.sound(Sounds.BRACE, 0.9F, 0.85F + 0.4F * charge / 100);
			hero.push(out.scale(-0.14).add(0, Math.min(0, hero.player.getDeltaMovement().y), 0));
		} else if (doing == Doing.KNEELING && !leaving) {
			meter = Math.min(100, meter + whole / most * 100 / config().bastionFull);
			show(Show.SPARKS, 0.6F + meter / 100, 0, body.add(out.scale(0.6)), body);
			hero.sound(Sounds.BRACE, 1, 0.7F + 0.4F * meter / 100);
		} else if ((doing == Doing.COUNTERING || doing == Doing.WARDING) && stopped > 0) {
			show(Show.SPARKS, 0.8F, 0, body.add(hero.ahead().scale(0.7)), body);
			hero.sound(Sounds.BRACE, 0.8F, 1);
			if (doing == Doing.COUNTERING) {
				guards.kick(mob);
			}
		}
	}

	// ---- The stored charge ----

	public float charge() {
		return charge;
	}

	public float meter() {
		return meter;
	}

	/** Stores more of it for the next weapon hit. */
	void gain(float percent) {
		if (percent > 0) {
			charge = Math.min(100, charge + percent);
			gained = now;
		}
	}

	/** Enough stored to break stone out of the ground. */
	boolean isLoaded() {
		return charge >= STONE * 100;
	}

	/** For testing. */
	public void set(float percent) {
		charge = percent;
		gained = now;
	}

	/** For testing. */
	public void setMeter(float percent) {
		meter = percent;
	}

	/** A weapon hit went through. The first one with something stored lets it go, on everyone that swing hits. */
	void landed(Mob mob, Hit hit) {
		if (hit.kind != Formulas.Kind.MELEE || hit.echo || hit.light) {
			return;
		}
		if (spending) {
			struck.add(mob);
			return;
		}
		if (charge <= 0) {
			return;
		}
		float part = charge / 100;
		charge = 0;
		spending = true;
		struck.clear();
		struck.add(mob);
		Gear.Weapon weapon = hit.weapon;
		hero.after(1, () -> let(weapon, part));
	}

	private void let(Gear.Weapon weapon, float part) {
		spending = false;
		Vec3 at = hero.player.position(), ahead = hero.ahead();
		double far = hero.reach(weapon.type().reach) + config().chargeReach * part;
		Set<Mob> all = new HashSet<>(struck);
		struck.clear();
		for (Mob mob : Spell.inside(hero.world(), Area.cone(at.x, at.z, hero.player.getYRot(), config().chargeWidth, far), at.y)) {
			if (hero.assassin.sees(at, mob)) {
				all.add(mob);
			}
		}
		for (Mob mob : all) {
			Combat.hit(hero, mob, Hit.melee(config().chargeHit * part).using(weapon).proc().push(thrown(mob, Spell.away(at, mob), config().chargePush * part)));
			sparks(mob, at);
		}
		show(Show.FAN, part >= STONE ? 2 : 1, config().chargeWidth, at, at.add(ahead.scale(far)));
		hero.sound(Sounds.RELEASE, 0.5F + 0.5F * part, 1.15F - 0.25F * part);
		shake(0.8F + 1.4F * part);
	}

	// ---- Every tick ----

	void tick() {
		now++;
		net.minecraft.world.entity.player.Input keys = hero.player.getLastClientInput();
		if (keys.forward() != keys.backward() || keys.left() != keys.right()) {
			headed = hero.heading();
			headedAt = now;
		}
		defy();
		if (charge > 0 && now - gained >= config().chargeLasts) {
			charge = 0;
		}
		if (doing != Doing.NOTHING) {
			if (Status.isHelpless(hero.player) || Downed.is(hero.player) || !hero.player.isAlive()) {
				stop(); // whoever is interrupted lets nothing go
			} else {
				hero.busyFor(2);
				switch (doing) {
					case ABSORBING -> absorbing();
					case BULLDOZING -> bulldozing();
					case HOVERING -> upheaval.hovering();
					case COUNTERING -> guards.countering(now - began);
					case WARDING -> guards.warding(now - began);
					default -> kneeling();
				}
			}
		}
		guards.tick();
		int full = Math.round(Math.max(charge, meter));
		sync(ENERGY, full <= 0 ? 0 : Math.max(5, Math.round(full / 5F) * 5));
		sync(BLAST, doing == Doing.KNEELING ? (int) Math.round(radius() * 10) : 0);
	}

	void sync(AttachmentType<Integer> what, int value) {
		if (hero.player.getAttachedOrElse(what, 0) != value) {
			if (value == 0) {
				hero.player.removeAttached(what);
			} else {
				hero.player.setAttached(what, value);
			}
		}
	}

	/** Ends whatever they're doing, and only now does it start to recharge. */
	void stop() {
		Doing old = doing;
		doing = Doing.NOTHING;
		turn++;
		meter = 0;
		leaving = false;
		if (old == Doing.NOTHING) {
			return;
		}
		switch (old) {
			case ABSORBING -> hero.cool(ABSORPTION, config().absorbCooldown);
			case BULLDOZING -> hero.cool(BULLDOZE, config().bullCooldown);
			case HOVERING -> hero.cool(Upheaval.SKYBREAKER, config().skyCooldown);
			case COUNTERING -> hero.cool(Bulwark.COUNTER, config().counterCooldown);
			case WARDING -> hero.cool(Bulwark.RAZOR, config().razorCooldown);
			default -> hero.cool(BASTION, config().bastionCooldown);
		}
		hero.arms.act(Arms.FREE);
		if (old == Doing.BULLDOZING || old == Doing.KNEELING || old == Doing.HOVERING) {
			Net.tell(hero.player, "ride", "stop");
		}
		Net.play(hero.player, null);
		hero.unbusy();
		hero.refresh();
	}

	/** Over without anything ending: what comes next takes it from here. */
	void settle() {
		doing = Doing.NOTHING;
		turn++;
	}

	void reset() {
		stop();
		guards.reset();
		charge = 0;
		steps = enemies = 0;
		spending = false;
		struck.clear();
		sync(ENERGY, 0);
		sync(BLAST, 0);
	}

	void begin(Doing what, String id, int action, Move move) {
		hero.refund(Abilities.get(id)); // see stop
		hero.arms.drop();
		doing = what;
		began = now;
		turn++;
		hero.arms.act(action);
		hero.play(move);
		hero.busyFor(2);
		hero.refresh();
	}

	// ---- What the buttons need to know ----

	static boolean isOurs(Ability ability) {
		return ability != null && OURS.contains(ability.id());
	}

	/** Why it can't go off right now even though it's ready, so that it costs nothing. null when it can. */
	String problem(Ability ability, LivingEntity target) {
		String big = isOurs(ability) ? upheaval.problem(ability) : null;
		return big != null || !isOurs(ability) ? big : guards.problem(ability, target);
	}

	/** Any button while they're in the middle of something. Returns whether it was for us. */
	boolean press(Slot slot) {
		Ability ability = slot == Slot.ABILITY_1 || slot == Slot.ABILITY_2 ? hero.equipped(slot) : null;
		if (doing == Doing.NOTHING) {
			if (ability != null && ability.id().equals(Bulwark.SEVERANCE) && guards.isWaiting()) {
				guards.sever();
				hero.hush(slot, 7);
				return true;
			}
			return false;
		}
		if (doing == Doing.HOVERING) {
			upheaval.press(slot, ability);
			return true;
		}
		if (ability != null) {
			if (doing == Doing.ABSORBING && ability.id().equals(ABSORPTION) && now - began >= config().absorbLeast) {
				stop();
				hero.hush(slot, 8); // the same press comes a few times
			} else if (now - began >= config().absorbLeast && (doing == Doing.COUNTERING && ability.id().equals(Bulwark.COUNTER) || doing == Doing.WARDING && ability.id().equals(Bulwark.RAZOR))) {
				stop();
				hero.hush(slot, 8);
			} else if (doing == Doing.KNEELING && !leaving && ability.id().equals(BASTION) && now - began >= config().bastionLeast) {
				release();
				hero.hush(slot, 12);
			}
		}
		return true;
	}

	/** The ability that's still going, or null. */
	String active() {
		return switch (doing) {
			case ABSORBING -> ABSORPTION;
			case BULLDOZING -> BULLDOZE;
			case KNEELING -> BASTION;
			case HOVERING -> Upheaval.SKYBREAKER;
			case COUNTERING -> Bulwark.COUNTER;
			case WARDING -> Bulwark.RAZOR;
			default -> guards.active();
		};
	}

	/** Percent of its time. */
	int activeLeft() {
		if (doing == Doing.NOTHING) {
			return guards.activeLeft();
		}
		if (doing == Doing.HOVERING) {
			return upheaval.hoverLeft();
		}
		int all = switch (doing) {
			case ABSORBING -> config().absorbTicks;
			case BULLDOZING -> config().bullTicks;
			case COUNTERING -> config().counterTicks;
			case WARDING -> config().razorTicks;
			default -> config().bastionTicks;
		};
		return Math.max(0, 100 - (now - began) * 100 / all);
	}

	/** For testing. */
	public String doing() {
		return doing.name();
	}

	// ---- Groundbreaker ----

	private void groundbreaker() {
		boolean walking = now - headedAt <= config().leapGrace, flying = !hero.player.onGround();
		if (!walking && !flying) {
			stomp();
			return;
		}
		turn++; // no stomp anymore
		List<Vec3> arc = leap(walking ? headed : hero.ahead(), config().leapDistance, config().leapHeight, config().leapTicks);
		int ticks = arc.size();
		double radius = hero.reach(config().leapRadius);
		Vec3 from = hero.player.position(), to = arc.getLast();
		Assassin.Trip trip = hero.assassin.new Trip();
		arc.forEach(trip::to);
		trip.at(Math.max(1, ticks - 2), () -> hero.play(Move.POUND));
		trip.then(() -> {
			hero.busyFor(4);
			slam(to, radius, false);
		});
		hero.play(Move.VAULTING);
		hero.sound(Sounds.WHOOSH, 0.8F, 0.6F);
		hero.sound(Sounds.THUD, 0.5F, 1.3F);
		show(Show.BLAST, 1.5F, 0, from);
		Net.crack(hero.world(), from, 1.2, 24);
		shake(0.6F);
		Net.mark(hero.world(), Area.circle(to.x, to.z, radius), to.y, ticks, Net.OWN, true);
		hero.assassin.start(trip);
		hero.noFallFor(ticks + 30);
	}

	private void stomp() {
		int ticks = config().stompTicks, early = 2, asked = now;
		double radius = hero.reach(config().stompRadius);
		hero.play(Move.STOMP);
		hero.busyFor(ticks + 4);
		int mine = ++turn;
		hero.after(early, () -> {
			if (mine != turn) {
				return;
			}
			if (headedAt > asked) { // they pressed both at once, and the key for walking came in second
				groundbreaker();
				return;
			}
			Vec3 at = hero.player.position();
			Net.tell(hero.player, "ride", "root " + (ticks + 2 - early));
			Net.mark(hero.world(), Area.circle(at.x, at.z, radius), at.y, ticks - early, Net.OWN, true);
		});
		hero.after(ticks, () -> {
			if (mine == turn && !Status.isHelpless(hero.player) && !Downed.is(hero.player)) {
				slam(hero.player.position(), radius, true);
			}
		});
	}

	private void slam(Vec3 at, double radius, boolean stomp) {
		show(Show.BLAST, (float) radius, 0, at);
		Net.crack(hero.world(), at, radius * 0.5, 30);
		hero.sound(Sounds.THUD, 1, stomp ? 0.85F : 1);
		shake(1.4F);
		for (Mob mob : hero.assassin.near(at, radius)) {
			if (!hero.assassin.sees(at, mob)) {
				continue;
			}
			Hit hit = Hit.melee(config().ground);
			boolean small = !Assassin.isHeavy(mob);
			if (!stomp) {
				hit.push(thrown(mob, Spell.away(at, mob), config().groundPush));
			} else if (small) {
				hit.push(new Vec3(0, 0.16, 0)).with(Status.STUN, config().stompStun);
			}
			Combat.hit(hero, mob, hit);
			sparks(mob, at);
		}
		Crates.sweep(hero.player, radius);
	}

	/** The longest leap that way that doesn't end down a hole. It can cross one. Straight up and down when there's nowhere to go. */
	List<Vec3> leap(Vec3 way, double most, double high, int ticks) {
		double floor = hero.player.getY() - (hero.player.onGround() ? 0 : 3) - config().leapDrop;
		for (double far = most; far >= 1.5; far -= 0.5) {
			List<Vec3> arc = arc(way, far, most / ticks / 4, high, ticks);
			if (arc.getLast().y >= floor) {
				return arc;
			}
		}
		return arc(way, 0, 0, high, ticks);
	}

	/** Tick by tick, up over whatever is in the way and sliding down what's too high. */
	private List<Vec3> arc(Vec3 way, double far, double step, double high, int ticks) {
		double gravity = 8 * high / (ticks * ticks), up = gravity * ticks / 2, gone = 0;
		Vec3 at = hero.player.position();
		List<Vec3> arc = new java.util.ArrayList<>();
		for (int i = 0; i < ticks + 40; i++) {
			boolean down = false;
			for (int k = 0; k < 4 && !down; k++) {
				Vec3 rise = at.add(0, up / 4, 0);
				if (hero.assassin.fits(rise)) {
					at = rise;
				} else if (up <= 0) {
					down = true;
				} else {
					up = 0; // the ceiling
				}
				Vec3 on = at.add(way.scale(Math.min(step, far - gone)));
				if (!down && gone < far && hero.assassin.fits(on)) {
					at = on;
					gone += step;
				}
			}
			up = Math.max(-1.6, up - gravity);
			arc.add(at);
			if (down) {
				break;
			}
		}
		return arc;
	}

	// ---- Power Absorption ----

	private void absorb() {
		begin(Doing.ABSORBING, ABSORPTION, Arms.BRACING, Move.BRACE);
		hero.sound(Sounds.CHARGE, 0.5F, 0.8F);
	}

	private void absorbing() {
		int time = now - began;
		hero.quietBuff("absorption", StatBlock.of(Stat.MOVE_SPEED, -config().absorbSlow), 3);
		if (time >= config().absorbTicks) {
			stop();
		} else if (time % 14 == 0 && charge > 0) {
			hero.sound(Sounds.CHARGE, 0.15F + 0.35F * charge / 100, 0.8F + 0.7F * charge / 100);
		}
	}

	// ---- Bulldoze ----

	private void bulldoze() {
		begin(Doing.BULLDOZING, BULLDOZE, Arms.BULLDOZING, Move.BULLDOZE);
		run.clear();
		stuck = 0;
		last = hero.player.position();
		hero.noFallFor(config().bullTicks + 20);
		hero.sound(Sounds.RELEASE, 0.6F, 0.8F);
		hero.sound(SoundEvents.RAVAGER_ROAR, 0.5F, 1.2F);
		Net.tell(hero.player, "ride", String.format(java.util.Locale.ROOT, "bulldoze %.4f %.4f %d %.4f", config().bullSlow / 20, config().bullFast / 20, config().bullRamp, config().bullTurn / config().bullTicks));
	}

	private void bulldozing() {
		int time = now - began;
		Vec3 at = hero.player.position(), ahead = hero.ahead(), side = new Vec3(-ahead.z, 0, ahead.x), chest = at.add(0, 1.1, 0);
		stuck = time > 6 && at.subtract(last).horizontalDistance() < config().bullSlow / 20 * 0.35 ? stuck + 1 : 0;
		last = at;
		boolean wall = stuck >= 4 || hero.world().clip(new ClipContext(chest, chest.add(ahead.scale(0.75)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, hero.player)).getType() != HitResult.Type.MISS;
		boolean big = false;
		for (Mob mob : hero.assassin.near(at, 3.5)) {
			Vec3 to = mob.position().subtract(at);
			double half = mob.getBbWidth() / 2, along = to.dot(ahead), across = to.dot(side);
			if (along < -0.6 || along > 1.5 + half || Math.abs(across) > config().bullWidth / 2 + half || Math.abs(to.y) > 2.2) {
				continue;
			}
			if (Assassin.isHeavy(mob)) {
				big |= along > 0 && Math.abs(across) < 0.4 + half;
			} else if (run.add(mob)) {
				Vec3 out = side.scale(across < 0 ? -1 : 1).add(ahead.scale(0.35)).normalize();
				Combat.hit(hero, mob, Hit.melee(config().bull).push(thrown(mob, out, config().bullPush)));
				sparks(mob, at);
				hero.sound(Sounds.THUD, 0.7F, 1.25F + 0.05F * Math.min(6, run.size()));
				shake(0.5F);
			}
		}
		if (time % 2 == 0) {
			show(Show.DUST, 1, 0, at, at.subtract(ahead));
		}
		if (time % 4 == 0) {
			hero.sound(SoundEvents.RAVAGER_STEP, 0.6F, 0.8F);
		}
		if (wall || big || time >= config().bullTicks || time > 2 && hero.player.onGround() && isDrop(hero.player, ahead)) {
			ram();
		}
	}

	/** Works on both sides: whether there's nothing to stand on right ahead. */
	public static boolean isDrop(Player player, Vec3 ahead) {
		return player.level().noCollision(player, player.getBoundingBox().deflate(0.05).move(ahead.scale(0.7)).expandTowards(0, -1.7, 0));
	}

	private void ram() {
		int many = run.size();
		stop();
		int mine = turn;
		hero.play(Move.RAM);
		hero.busyFor(9);
		Net.tell(hero.player, "ride", "hold 8");
		hero.after(3, () -> {
			if (mine != turn || Status.isHelpless(hero.player) || Downed.is(hero.player)) {
				return;
			}
			Vec3 at = hero.player.position();
			double far = hero.reach(config().slamRadius);
			double strength = Math.min(config().slamMost, config().slam + config().slamEach * many);
			boolean most = strength >= config().slamMost * STONE;
			Net.mark(hero.world(), Area.circle(at.x, at.z, far), at.y, 8, Net.OWN, false);
			show(Show.BLAST, (float) far, most ? 2 : 1, at);
			Net.crack(hero.world(), at, far * 0.5, 30);
			hero.sound(Sounds.THUD, 1, 0.8F);
			hero.sound(Sounds.RELEASE, 0.7F, 1);
			if (most) {
				hero.sound(Sounds.STONE, 0.9F, 1);
			}
			shake(1.6F);
			for (Mob mob : hero.assassin.near(at, far)) {
				if (hero.assassin.sees(at, mob)) {
					Combat.hit(hero, mob, Hit.melee(strength).push(thrown(mob, Spell.away(at, mob), config().bullPush)));
					sparks(mob, at);
				}
			}
			Crates.sweep(hero.player, far);
		});
	}

	// ---- Iron Bastion ----

	private void bastion() {
		begin(Doing.KNEELING, BASTION, Arms.KNEELING, Move.KNEEL);
		meter = 0;
		hero.sound(Sounds.THUD, 0.7F, 0.8F);
		Net.tell(hero.player, "ride", "root " + (config().bastionTicks + 20));
	}

	private double radius() {
		return hero.reach(config().bastionNear + (config().bastionFar - config().bastionNear) * meter / 100);
	}

	private void kneeling() {
		int time = now - began;
		if (leaving) {
			return;
		}
		if (time >= config().bastionTicks) {
			release();
			return;
		}
		if (time % 10 == 0 && enemies > 0) {
			hero.restore(config().bastionHeal / 200);
		}
		if (time % 5 == 0) {
			show(Show.PULL, meter / 100, 0, hero.player.position());
		}
		if (time % 20 == 10) {
			Net.crack(hero.world(), hero.player.position(), 0.8 + 2 * meter / 100, 26);
			hero.sound(Sounds.CHARGE, 0.3F + 0.5F * meter / 100, 0.6F + 0.8F * meter / 100);
			if (meter >= STONE * 100) {
				hero.sound(Sounds.STONE, 0.5F, 1.3F);
			}
		}
	}

	private void release() {
		leaving = true;
		hero.play(Move.BURST);
		hero.sound(Sounds.INHALE, 0.7F, 0.7F);
		int mine = turn;
		hero.after(config().bastionRelease, () -> {
			if (mine != turn || doing != Doing.KNEELING) {
				return;
			}
			double part = meter / 100, radius = radius();
			Vec3 at = hero.player.position();
			boolean most = part >= STONE;
			doing = Doing.NOTHING; // the pose finishes by itself
			turn++;
			meter = 0;
			leaving = false;
			hero.cool(BASTION, config().bastionCooldown);
			hero.arms.act(Arms.FREE);
			Net.tell(hero.player, "ride", "stop");
			hero.busyFor(4);
			show(Show.BLAST, (float) radius, most ? 2 : 1, at);
			Net.crack(hero.world(), at, radius * 0.7, 50);
			hero.sound(Sounds.RELEASE, 1, 1 - 0.3F * (float) part);
			hero.sound(Sounds.THUD, 1, 0.75F);
			if (most) {
				hero.sound(Sounds.STONE, 1, 0.8F);
			}
			shake(1.5F + 2 * (float) part);
			double strength = config().bastionLow + (config().bastionHigh - config().bastionLow) * part, far = config().bastionPush + (config().bastionPushFull - config().bastionPush) * part;
			for (Mob mob : hero.assassin.near(at, radius)) {
				if (hero.assassin.sees(at, mob)) {
					Combat.hit(hero, mob, Hit.melee(strength).push(thrown(mob, Spell.away(at, mob), far)));
					sparks(mob, at);
				}
			}
			Crates.sweep(hero.player, radius);
		});
	}

	// ---- Shared ----

	/** The speed that takes an enemy about this many blocks, with a little lift. Big ones stay where they are. */
	static Vec3 thrown(LivingEntity mob, Vec3 way, double blocks) {
		if (mob instanceof Mob one && Assassin.isHeavy(one)) {
			return null;
		}
		double lift = 0.14 + 0.035 * blocks, ticks = 2 * lift / 0.08, kept = Math.pow(0.91, ticks);
		return way.scale(blocks / ((1 - kept) / 0.09 + kept * 1.2)).add(0, lift, 0);
	}

	void sparks(Mob mob, Vec3 from) {
		show(Show.SPARKS, 1, 0, mob.getBoundingBox().getCenter(), from.add(0, 1, 0));
	}

	/** detail is degrees for a FAN. For a BLAST, 2 means stone comes up with it, and for a FAN power says so. */
	void show(int kind, float power, double detail, Vec3... points) {
		Net.gust(hero.player, new Net.Gust(hero.player.getId(), kind, hero.player.getRandom().nextInt(1 << 20), 10, power, (int) detail, List.of(points)));
	}

	/** Only their own picture. */
	void shake(float much) {
		Net.tell(hero.player, "kick", Float.toString(much));
	}
}
