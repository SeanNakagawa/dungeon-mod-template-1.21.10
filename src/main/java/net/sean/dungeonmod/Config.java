package net.sean.dungeonmod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Balance numbers you might want to change without touching code. The game writes all of them to
 * config/dungeon-mod-defaults.json so you can see them. To change some, put just those in config/dungeon-mod-balance.json,
 * in the same shape, and use /dungeon reload.
 */
public final class Config {
	public static final class Run {
		/** The dungeon falls apart after this many minutes. */
		public int minutes = 45;
		/** How long you can stay after the last boss. */
		public int secondsAfterBoss = 120;
		/** Seconds of standing in the exit before you go. */
		public float exitSeconds = 1;
	}

	public static final class Events {
		/** Chance for each fitting room, and more on deeper floors. */
		public float chance = 0.22F, perFloor = 0.015F;
		/** The most in one dungeon. No kind comes up twice. */
		public int most = 3;
		public int survivalWaves = 3, survivalSeconds = 18;
		public int defendSeconds = 45;
		public int portals = 3;
		public int timedSeconds = 50;
		public int shrineSeconds = 30;
		/** How much harder each floor makes all of them. */
		public float harderPerFloor = 0.06F;
	}

	public static final class RoomModifiers {
		public float chance = 0.18F, perFloor = 0.025F;
		/** From this floor a room can have two. */
		public int twoFromFloor = 6;
		public float bloodMoonHealth = 1.3F, bloodMoonDamage = 1.2F, bloodMoonLuck = 1.6F;
		public float instabilityMana = 35, instabilityChance = 0.2F;
		public int reinforcementWaves = 2, reinforcementSeconds = 11;
		public float cursedStandSeconds = 2.5F;
		public float empowerSeconds = 20;
		public float collapseSeconds = 7;
		public float droughtRegen = 0.35F, droughtManaPerKill = 15;
		public float predatorSpeed = 1.2F, predatorAlone = 3;
		public float treasureDamage = 1.15F, treasureCoins = 2, treasureLuck = 1.8F;
	}

	public static final class Secrets {
		/** Chance that a dungeon has one, and for a second one after that. */
		public float first = 0.8F, second = 0.35F;
		public int wallHits = 4;
	}

	public static final class Altars {
		public float chance = 0.5F;
		public int firstFloor = 1;
		/** Someone who opened it and walked off gives it up after this long. */
		public int lockSeconds = 45;
		public float bossHealth = 1.35F, bossLuck = 2.5F, damage = 20, health = -20, luck = 60, elites = 0.15F, timeLeft = 0.5F, attackSpeed = 15,
				abilityDamage = 30, manaRegen = -2, defense = 40, foeHealth = 1.25F, lifesteal = 5, healing = -40, essence = 1.75F;
		public int foeLevels = 4;
	}

	public static final class Traps {
		public float chance = 0.35F;
		/** Percent of whoever steps on it. Defense, shields and dodging still help. */
		public float spikePercent = 15, ventPercent = 6;
		public int warnTicks = 9, outTicks = 14, restTicks = 30;
	}

	public static final class Merchants {
		public float dungeonChance = 0.45F;
		public int dungeonStock = 5;
		/** Coins by rarity, common first. */
		public int[] prices = {250, 600, 1400, 3200, 7500, 16000};
		/** What an upgrade for just this run costs, by rarity. */
		public int[] runPrices = {90, 160, 300, 520, 900, 1500};
		public float dungeonMarkup = 1.15F;
	}

	public static final class Upgrades {
		public int slots = 6;
		/** The seventh slot at this level of any class, the eighth and ninth when these floors open. */
		public int seventhLevel = 10, eighthFloor = 5, ninthFloor = 9;
		/** All the "more damage when..." effects together never go past this. */
		public float conditionalDamageCap = 60;
	}

	public static final class Rewards {
		/** How many can be in the pool, and how few. */
		public int pool = 15, least = 6;
	}

	public static final class Scoring {
		/** What each part is worth. They don't have to add up to 100. */
		public float completion = 25, speed = 15, exploration = 20, combat = 15, survival = 15, teamwork = 10;
		public float s = 90, a = 76, b = 60;
		/** A lost run with at least this much is a D. */
		public float d = 28;
		/** Minutes that still count as fast, and minutes that are worth nothing, on floor 1. Every floor adds perFloor. */
		public float fastMinutes = 5, slowMinutes = 16, minutesPerFloor = 1.5F;
		public float downCost = 0.15F, deathCost = 0.3F;
		/** XP, Essence and Aether for a plain clear of floor 1, and what each rank multiplies it by: S A B C D F. */
		public float xp = 120, essence = 12, aether = 2;
		public float[] rank = {2, 1.6F, 1.3F, 1, 0.35F, 0.15F};
		public float moreEachFloor = 0.35F;
	}

	/** The shortsword, dagger, flail and longsword. Times are in ticks, 20 to a second, and strengths are compared to a normal swing. */
	public static final class Weapons {
		/** Momentum: how many stacks, how much faster each makes you in percent, how long it holds, and how fast it goes after that. */
		public int momentumMost = 10, momentumTicks = 60, momentumFade = 5;
		public float momentumSpeed = 2;
		public double finisher = 1.8;
		/** Blade Flurry with two swords. One sword does half as many. */
		public int flurryStrikes = 8, flurryCooldown = 160;
		public double flurryStrength = 0.7;

		/** Percent slower with something else in the other hand, and the extra crit chance from behind. */
		public float oddPair = 10, backCrit = 40;
		public double rushDistance = 7, rushStrength = 1.5;
		/** rushSafe and returnSafe are how long nothing can hurt you. rushSpeed is Attack Speed until you go back or can't anymore. */
		public int rushTicks = 4, rushSafe = 3, rushCooldown = 140, bleedTicks = 60, returnWindow = 21, returnTicks = 2, returnSafe = 1;
		public float rushSpeed = 15;

		public double flailRange = 10, flailSpeed = 2.1, flailPush = 0.95, razorWidth = 10;
		public int reelTicks = 6, chargeTicks = 30, cycloneCooldown = 120;
		public float chargeSlow = 35;
		/** Chain Cyclone at no charge and at full charge: how far, how wide in degrees, and how hard. */
		public double cycloneLeast = 4, cycloneMost = 9, arcLeast = 110, arcMost = 220, cycloneWeak = 0.6, cycloneStrong = 1.8;

		/** Percent of a hit from the front that the sword takes, how wide the front is, and how much Integrity goes for each percent of your health it saved. */
		public float guardBlocks = 85, guardWidth = 150, guardDrain = 1, guardSlow = 60;
		public float guardStart = 25, counterCost = 45, guardRefill = 14;
		public int guardWait = 30;
		public double counterStrength = 1.35, counterReach = 5.6, counterPush = 0.85;

		/** War Hammer. The lists go by stage of Momentum, 1 to 4, in percent. hammerReturn is how long it waits before it goes back to dragging. */
		public double hammerReach = 4, hammerPush = 0.75;
		public float hammerArc = 175, hammerPushUp = 15, hammerSlow = 12, hammerSwingSlow = 25;
		public int[] hammerSpeed = {100, 115, 135, 160}, hammerDamage = {100, 100, 110, 120};
		public int hammerDown = 28, hammerGrace = 0, hammerReturn = 30;
		/** Earthshatter with no Momentum and with all of it. shatterEdge is percent of the push that's left at the edge. */
		public int shatterCooldown = 80, shatterTicks = 22, shatterSlow = 30;
		public double shatterWeak = 0.7, shatterStrong = 2.6, shatterLeast = 2.4, shatterMost = 7, shatterPush = 1.0, shatterLift = 0.5;
		public float shatterEdge = 25;

		/** Hook and Haul: how far and wide it catches, how far you step in, and how hard it bites. Then in ticks: the reach, the pull, how long a miss leaves you open, and the cooldown with and without a catch. */
		public double haulRange = 5, haulWidth = 1.8, haulStep = 0.9, haulStrength = 0.6;
		public int haulReach = 5, haulTicks = 6, haulStumble = 10, haulCooldown = 120, haulMiss = 60;
		/** How long they can't act, how long they take more damage, and how long left click goes straight to the slam. */
		public int haulStun = 16, haulExposed = 40, haulSlam = 24;

		/** Guard Spear. lanceSpeed is blocks and lanceTurn degrees, both each second. */
		/** Percent less damage while they charge. */
		public float lanceGuard = 20;
		public float thrustBehind = 50, lanceSpeed = 8.5F, lanceTurn = 50;
		public int lanceTicks = 70, lanceMost = 5, lanceCooldown = 120, lanceBleed = 60, vaultStun = 16;
		public double lanceWidth = 1.5, lanceCatch = 0.6, lanceBump = 0.06, releaseStrength = 0.8, releasePush = 1.15, reversalStrength = 2.2, vaultFour = 3.4, vaultFive = 4.2, vaultRadius = 4.5;

		/** Hook Swords. The meter is in percent: how much one enemy hit gives, how long it holds in ticks, how much goes each second after that, and what each move costs. */
		public float hookGain = 5, hookDecay = 20, hookGuardCost = 65, hookLinkCost = 75, hookSlingCost = 90, hookSlamCost = 95;
		public int hookWait = 100, hookBleed = 60, hookLinkTicks = 80, hookSlamStun = 44;
		public double hookCross = 1.8, hookParry = 2, hookLinkStrength = 1.25, hookLinkMost = 1.8, hookLinkReach = 3.9, hookSlingRange = 18, hookSlamRange = 5, hookSlamStrength = 12;
		public float hookLinkSlow = 25;
	}

	/** Marksman weapons. Times are ticks, widths degrees, slows percent. */
	public static final class Marksman {
		/** How much more an enhanced crit adds than a crit. At 2 and 100% Crit Damage a crit is double and an enhanced one triple. */
		public float enhancedScale = 2;
		/** How the charge under the crosshair looks: 0 a thin gray line, 1 notches, 2 silver. */
		public int chargeBar = 2;
		/** What a shot that was barely charged is worth. */
		public double weakest = 0.25;

		public double longbowSpeed = 2.3;
		public float longbowSlow = 15;
		public int focusTicks = 100, focusCooldown = 200;
		public float focusSlow = 45, focusHead = 15, focusZoom = 1.9F;

		public int volleyArrows = 9, volleyCooldown = 100;
		public double volleyWidth = 26, volleyStrength = 0.6;

		public float crossbowSlow = 35, crossbowArmor = 25, piercingArmor = 70;
		public double crossbowPierce = 2, crossbowKeeps = 0.75, piercingStrength = 1.35;
		public int piercingMore = 4, piercingCooldown = 160;

		public int overloadTicks = 80, overloadRest = 26, overloadCooldown = 280;
		public float overloadExtra = 40;

		public int fanBolts = 9, fanCooldown = 120, fanTight = 30, fanMost = 60;
		public double fanWidth = 64, fanLeast = 5, fanStrength = 0.6;

		public float ballistaSlow = 65;
		public double ballistaSpeed = 2.8, ballistaPierce = 6, ballistaKeeps = 0.85, ballistaKick = 0.55;
		/** The harpoon: blocks a tick, how many it takes along, how long it flies, and what catching, bumping and the blast are worth. */
		public int anchorMost = 3, anchorFlight = 100, anchorCooldown = 240, anchorSlow = 50;
		public double anchorSpeed = 1.5, anchorCatch = 0.3, anchorBump = 0.1, anchorRadius = 4.5, anchorStrength = 1.1, anchorPush = 1.3;

		/** Zooms are how many times closer. hip is how far a shot can stray without aiming. Sensitivity is percent while aiming. */
		public float scopeZoom = 3.2F, scopeSlow = 25, scopeSensitivity = 40, sightsZoom = 1.5F, sightsSlow = 8, sightsSensitivity = 75;
		public double rifleHip = 0.35, pistolHip = 1, rifleKick = 3.2, pistolKick = 2;

		/** Thrown weapons that stay in: how long in a wall and in an enemy, and the most one player can have out. */
		public int wallTicks = 100, enemyTicks = 100, mostStuck = 48, mostInOne = 24;
		/** Rend: how long it lasts, how long it rests after the pull, how much faster you throw in percent, and what each one tears for. */
		public int rendTicks = 100, rendCooldown = 160;
		public float rendSpeed = 15;
		public double rendStrength = 1;

		public double discSpeed = 1.78, discRange = 50, discKeeps = 0.97, discReturn = 0.8, discHome = 1.265;
		/** discWait is how long it has to fly before it can be called back. */
		public int discBounces = 7, discWait = 6;

		public double bellowsReach = 15, bellowsWidth = 42;
		public float bellowsSlow = 15;
		public int bellowsBurn = 60, backdraftCooldown = 150, backdraftFire = 60;
		public double backdraftReach = 13, backdraftWidth = 95, backdraftStrength = 5, backdraftPush = 1.15;

		public double mortarSpeed = 1.15, mortarGravity = 0.045, mortarBounce = 0.45, mortarRadius = 3;
		public float mortarSlow = 40;
		public int mortarFuse = 20, clusterPieces = 6, clusterCooldown = 180;
		public double clusterRadius = 2.4, clusterStrength = 0.45;
	}

	/** The Berserker's speedster. Velocity is in percent, times in ticks, and strengths are compared to a normal swing. */
	public static final class Assassin {
		/** Percent a second while you move, and for a movement ability at most once every boostRest. */
		public float gain = 10, boost = 25;
		public int boostRest = 60;
		/** How long it holds after you stop or hit something, and how long all of it takes to drain. */
		public int grace = 30, drainTicks = 60;
		public float lostWhenHit = 10;
		/** Where the stronger versions start, and where you lose them again. */
		public float full = 80, leavesFull = 65;
		/** Percent of extra speed with a full bar, on top of the Move Speed cap. */
		public float speed = 40;

		public int stepTicks = 60;
		public double stepDistance = 7;
		public double ricochet = 1.5;
		public double deadStop = 0.8, thrown = 1.05;
		public int eyewallTicks = 60;
		public double eyewall = 0.7, eyewallFull = 0.95;

		public double updraftHeight = 6;
		public int updraftSafe = 10;
		public int rewindTicks = 120, rewindCooldown = 280;
		/** Velocity Vault: percent stored for each block you run, and how far it takes you empty and full. */
		public float vaultPerBlock = 3.6F;
		public int vaultTicks = 100, vaultCooldown = 240;
		public double vaultNear = 5, vaultFar = 16, vaultJump = 1, vaultLand = 2, vaultLandMore = 2;
		public double sonicNear = 9, sonicFar = 13, sonic = 2.2, sonicFull = 2.9;
		public double crosscut = 15, crosscutPass = 0.7, crosscutFull = 0.75;
		public double windbreak = 10, windbreakHit = 0.8, windbreakFull = 1;
		public double aftershockNear = 8, aftershockFar = 12, aftershock = 2.8, aftershockFull = 3.6;
		public int aftershockTicks = 16;
		public double perforation = 0.75, perforationLast = 1.2;
		/** Each of the 21 or 32 cuts. */
		public double chainReaction = 0.5;
		public int zoneCharge = 24;
		public double zoneDash = 20, zone = 6, zoneFull = 8;
		/** Each of about 20 hits on the main target. Slower weapons hit less often and harder. */
		public double thousand = 0.4, thousandEnd = 5.3, thousandEndFull = 6.5;
		public int thousandTicks = 60;
		/** Terminal Incision: ticks to wait before the first click counts, and before it ends by itself. */
		public int incisionCharge = 8, incisionWait = 80, incisionTicks = 40;
		public double incisionNear = 14, incisionFar = 18, incision = 0.5, incisionFull = 0.6;
		/** Percent of the ultimate it costs to call it off, and whether that still works after the first cut. */
		public float cancelPrice = 25;
		public boolean cancelBetweenCuts = false;
	}

	/** The Berserker's bruiser. Times are in ticks, health and damage in percent, and strengths are compared to a normal swing. */
	public static final class Vanguard {
		/** The most all damage reduction together can take off a hit, and the most while a block is up. */
		public float mostReduction = 75, mostBlocking = 85;

		/** Defiance: how close, how many it takes, and what each one gives. hold is how long it stays after they're gone, and drop how long each step takes to go. */
		public double range = 6;
		public int most = 6, hold = 40, drop = 20;
		public float damageEach = 3.5F, guardEach = 2.5F;

		/** What a full charge adds to the next weapon hit. push is in blocks, here and below. */
		public int chargeLasts = 120;
		public double chargeHit = 2.5, chargeReach = 2, chargePush = 5, chargeWidth = 110;

		/** leapGrace is how many ticks after walking it still counts, and leapDrop how far down a leap may end. */
		public int groundCooldown = 120, leapTicks = 11, leapGrace = 6, stompTicks = 7, stompStun = 12;
		public double leapDistance = 9, leapHeight = 2.4, leapRadius = 3.5, leapDrop = 3.5, stompRadius = 4.5, ground = 1.4, groundPush = 2;

		/** absorbFull is the part of your full health you have to stop for a full charge. */
		public int absorbTicks = 100, absorbCooldown = 200, absorbLeast = 6;
		public float absorbBlocks = 55, absorbFull = 0.4F, absorbSlow = 40;
		public double absorbWidth = 120;

		/** Speeds are blocks a second, and turn is degrees over the whole run. */
		public int bullTicks = 40, bullRamp = 12, bullCooldown = 240;
		public double bullSlow = 6, bullFast = 9.5, bullTurn = 120, bullWidth = 1.7, bull = 0.9, bullPush = 2;
		public float bullGuard = 30;
		public double slam = 1.2, slamEach = 0.2, slamMost = 2.4, slamRadius = 5;

		/** bastionFull is the part of your full health you have to be hit for, before anything makes it smaller. bastionHeal is a second. */
		public int bastionTicks = 80, bastionDown = 6, bastionLeast = 10, bastionRelease = 5, bastionCooldown = 360;
		public float bastionBlocks = 70, bastionFull = 0.6F, bastionHeal = 3;
		public double bastionNear = 4, bastionFar = 7, bastionLow = 0.8, bastionHigh = 4, bastionPush = 4, bastionPushFull = 8;

		/** Landfall. The ones with Up are for looking up. landEach, landMini and landBoss are what each enemy hit stores, in percent. */
		public int landCooldown = 180, landTicks = 11;
		public double landFar = 10, landFarUp = 6, landHigh = 2, landHighUp = 5, landWidth = 120, landReach = 4.5, land = 1.8, landPush = 2;
		public float landEach = 10, landMini = 20, landBoss = 30;

		/** Skybreaker. skyEdge is how much of the damage is left at the edge. */
		public int skyCooldown = 320, skyRise = 7, skyTicks = 60, skyDown = 6, skyKneel = 8;
		public double skyHigh = 5.5, skyRange = 14, skyRadius = 4, sky = 2.4, skyEdge = 0.6, skyPush = 2;

		/** Seismic Rupture. stoneHeavy is how hard a miniboss has to hit to break the wall at once, and stoneDoor how far it stays away from doorways. */
		public int seismicCooldown = 360, seismicTicks = 8, stoneTicks = 120, stoneWide = 7, stoneHigh = 3, stoneHits = 3;
		public double seismicFar = 6, seismicWide = 3, seismic = 1.6, seismicPush = 3, stoneCurve = 1, stoneDoor = 2;
		public float stoneHeavy = 20;

		/** Calibrated Severance. severAuto is how long it stays open by itself after each hit, severAgain how long you can press once more, and severLate how late a press may come. severBoss is percent of a boss's health. */
		public int severCooldown = 200, severTicks = 7, severAuto = 6, severAgain = 20, severMost = 5, severMiss = 12, severLate = 2;
		public float severBack = 2, severBoss = 3;
		public double severPush = 4;
		/** About what an enemy's shot does on floor 1, for sending it back and for walls it hits. */
		public float shotWorth = 14;

		/** Defiant Counter. */
		public int counterCooldown = 280, counterTicks = 80, counterEvery = 14;
		public float counterBlocks = 60, counterSlow = 50;
		public double counterWidth = 150, counterReach = 3.5, counter = 1, counterPush = 4;

		/** Razor Ward. */
		public int razorCooldown = 280, razorTicks = 80, razorEvery = 10, razorMost = 3;
		public float razorBlocks = 45, razorSlow = 70;
		public double razorWidth = 120, razorReach = 5, razor = 0.25, razorPush = 0.6;

		/** Unbreakable. Guard and push are percent, and the ones with Each are for every enemy counted. */
		public int sturdyCooldown = 400, sturdyTicks = 100, sturdyEach = 10, sturdyMost = 160;
		public float sturdyGuard = 12, sturdyGuardEach = 3, sturdyPush = 40, sturdyPushEach = 10;

		/** Guardian's Wall. wallHealth is the part of your full health it has. */
		public int wallCooldown = 360, wallTicks = 160, wallSlow = 12;
		public double wallAhead = 2, wallWide = 5, wallHigh = 3;
		public float wallHealth = 1;

		public int challengeCooldown = 320, challengeTicks = 80, challengeMini = 50;
		public double challengeRange = 8;

		public int rallyCooldown = 400, rallyTicks = 100;
		public double rallyRange = 10;
		public float rallyGuard = 20, rallyEach = 5, rallyMost = 25;

		/** Intercept. interceptPart is how much of your full health the shield has, and interceptCharge what you get when it's broken. */
		public int interceptCooldown = 320, interceptTicks = 100;
		public double interceptRange = 20, intercept = 1.5, interceptRadius = 4, interceptPush = 4;
		public float interceptPart = 0.25F, interceptCharge = 60;
	}

	public static final class Pings {
		/** Seconds before the same player can ping again. */
		public float rest = 2;
		public int seconds = 10;
		public double range = 80;
	}

	public static final class Combos {
		public double range = 24;
		public float seconds = 4;
	}

	public static final class Collections {
		public int[] kills = {1, 5, 10, 25, 50};
	}

	public static final class Evolution {
		/** Multiplies every requirement. */
		public float effort = 1;
		public float attack = 1.15F;
	}

	/** Whether abilities and spells use mana. Off for now, for every class: they only have to recharge. */
	public boolean abilitiesCostMana = false;
	public Run run = new Run();
	public Events events = new Events();
	public RoomModifiers roomModifiers = new RoomModifiers();
	public Secrets secrets = new Secrets();
	public Altars altars = new Altars();
	public Traps traps = new Traps();
	public Merchants merchants = new Merchants();
	public Upgrades upgrades = new Upgrades();
	public Rewards rewards = new Rewards();
	public Scoring scoring = new Scoring();
	public Weapons weapons = new Weapons();
	public Marksman marksman = new Marksman();
	public Assassin assassin = new Assassin();
	public Vanguard vanguard = new Vanguard();
	public Pings pings = new Pings();
	public Combos combos = new Combos();
	public Collections collections = new Collections();
	public Evolution evolution = new Evolution();

	private static Config now = new Config();

	public static Config get() {
		return now;
	}

	/** Returns whether the file could be read. Without one, everything is at its default. */
	public static boolean load() {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Path folder = FabricLoader.getInstance().getConfigDir(), mine = folder.resolve("dungeon-mod-balance.json");
		try {
			Files.writeString(folder.resolve("dungeon-mod-defaults.json"), gson.toJson(new Config()));
			Config loaded = Files.exists(mine) ? gson.fromJson(Files.readString(mine), Config.class) : null;
			now = loaded == null ? new Config() : loaded;
			return true;
		} catch (IOException | JsonParseException problem) {
			DungeonMod.LOGGER.error("Couldn't read {}, using what was there before", mine, problem);
			return false;
		}
	}
}
