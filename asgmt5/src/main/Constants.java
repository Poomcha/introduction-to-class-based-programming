package main;

import java.awt.Color;

import javalib.worldimages.CircleImage;
import javalib.worldimages.OutlineMode;
import javalib.worldimages.Posn;
import javalib.worldimages.RectangleImage;
import javalib.worldimages.WorldImage;

interface Constants {
	int WIDTH = 1000;
	int HEIGHT = 500;

	double TICK_RATE = 1.0 / 28.0; // seconds per frame

	int TOWER_WIDTH = 30;
	int TOWER_HEIGHT = TOWER_WIDTH;
	Color TOWER_COLOR = Color.GREEN;
	WorldImage TOWER_IMAGE = new RectangleImage(TOWER_WIDTH, TOWER_HEIGHT, OutlineMode.OUTLINE, TOWER_COLOR);

	int BULLET_RADIUS = 2; // pixels
	int BULLET_RADIUS_LEVEL_UP = 2; // pixels
	int MAX_BULLET_RADIUS = 10; // pixels
	int MAX_BULLET_LEVEL = 23; // -1
	Color BULLET_COLOR = Color.PINK;
	int BULLET_SPEED = 8; // pixels per tick
	Posn BULLET_INITIAL_POS = new Posn(WIDTH / 2, HEIGHT - TOWER_HEIGHT);
	double BULLET_INITIAL_THETA = 90.0;
	WorldImage BULLET_INITIAL_IMAGE = new CircleImage(BULLET_RADIUS, OutlineMode.SOLID, BULLET_COLOR);

	double SHIP_SPAWN_FREQUENCY = 1.0; // seconds
	double SHIP_SPAWN_FREQUENCY_TICK = SHIP_SPAWN_FREQUENCY / TICK_RATE; // ticks
	int MIN_SHIP_SPAWN = 1;
	int MAX_SHIP_SPAWN = 3;
	int SHIP_RADIUS = (int) Math.round(HEIGHT / 30);
	Color SHIP_COLOR = Color.CYAN;
	int SHIP_SPEED = BULLET_SPEED / 2;
	int MIN_HEIGHT_SHIP_SPAWN = HEIGHT / 7;
	int MAX_HEIGHT_SHIP_SPAWN = 6 * HEIGHT / 7;
	WorldImage SHIP_IMAGE = new CircleImage(SHIP_RADIUS, OutlineMode.SOLID, SHIP_COLOR);

	Color FONT_COLOR = Color.BLACK;
	int FONT_SIZE = 13;
}