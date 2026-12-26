package net.sean.dungeonmod.client;

import org.joml.Quaternionf;

/** Someone who's being thrown around or lying flat, for whoever draws them. */
public interface Turned {
	Quaternionf dungeon$turned();

	float dungeon$raised();

	void dungeon$turn(Quaternionf turned, float raised);
}
