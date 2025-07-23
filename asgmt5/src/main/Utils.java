package main;

import java.util.Random;

import javalib.worldimages.Posn;

public class Utils {
	public static Posn randomShipPos(int minPosY, int maxPosY) {
		return new Posn(new Random().nextInt(0, 2) * Constants.WIDTH, new Random().nextInt(minPosY, maxPosY + 1));
	}
}
