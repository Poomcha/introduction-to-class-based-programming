package main;

import java.awt.Color;

import javalib.funworld.WorldScene;
import javalib.worldimages.CircleImage;
import javalib.worldimages.OutlineMode;
import javalib.worldimages.Posn;
import javalib.worldimages.RegularPolyImage;
import javalib.worldimages.WorldImage;

import tester.*;

interface IAsset {
	// move an asset
	IAsset move();

	// update pos based on theta and velocity
	Posn updatePos();

	// update x coord based on theta and velocity
	int updateX();

	// update y coord based on theta and velocity
	int updateY();

	// determines if 2 assets are colliding
	boolean collide(IAsset other);

	// determines if 1 asset collide with a list of assets
	boolean collide(ILoAssets assets);

	// determines distance from one center to another center based on position
	double distanceTo(Posn pos);

	// determines minimum distance between to assets
	double minDistanceTo(double radius);

	boolean isTower();

	boolean isShip();

	boolean isBullet();

	boolean isOnScreen();

	// render an asset on a scene
	WorldScene render(WorldScene scene);

	// explode a bullet
	ILoAssets explode();
}

abstract class AAsset implements IAsset {
	Posn pos;

	double theta;
	int velocity;

	WorldImage image;

	AAsset(Posn pos, double theta, int velocity, WorldImage image) {
		this.pos = pos;

		this.theta = theta;
		this.velocity = velocity;

		this.image = image;
	}

	abstract public IAsset move();

	public Posn updatePos() {
		return new Posn(this.updateX(), this.updateY());
	}

	public int updateX() {
		return this.pos.x + (int) Math.round(velocity * Math.cos(Math.toRadians(theta)));
	}

	public int updateY() {
		return this.pos.y + (int) Math.round(velocity * -Math.sin(Math.toRadians(theta)));
	}

	public boolean collide(IAsset other) {
		if (this.isTower() || other.isTower()) {
			return false;
		}
		return other.distanceTo(this.pos) <= other.minDistanceTo(this.image.getWidth() / 2);
	}

	public double distanceTo(Posn pos) {
		return Math.hypot(this.pos.x - pos.x, this.pos.y - pos.y);
	}

	public double minDistanceTo(double radius) {
		return Math.hypot(this.image.getWidth() / 2, radius);
	}

	abstract public boolean collide(ILoAssets assets);

	public boolean isTower() {
		return false;
	}

	public boolean isShip() {
		return false;
	}

	public boolean isBullet() {
		return false;
	}

	public boolean isOnScreen() {
		/*
		 * return this.pos.y + this.image.getWidth() / 2 > -5 || this.pos.y -
		 * this.image.getWidth() / 2 < Constants.HEIGHT + 5 || this.pos.x +
		 * this.image.getWidth() / 2 > -5 || this.pos.x - this.image.getWidth() / 2 <
		 * Constants.WIDTH + 5;
		 */
		return this.pos.y > 0 - this.image.getHeight() / 2 && this.pos.y < Constants.HEIGHT + this.image.getHeight() / 2
				&& this.pos.x > 0 - this.image.getWidth() / 2
				&& this.pos.x < Constants.WIDTH + this.image.getWidth() / 2;
	}

	public WorldScene render(WorldScene scene) {
		return scene.placeImageXY(this.image, this.pos.x, this.pos.y);
	}

	public ILoAssets explode() {
		return null;
	}
}

class Tower extends AAsset {
	Tower(Posn pos, double theta, int velocity, WorldImage image) {
		super(pos, theta, velocity, image);
	}

	Tower(Posn pos, WorldImage image) {
		this(pos, 90, 0, image);
	}

	@Override
	public IAsset move() {
		return this;
	}

	@Override
	public int updateX() {
		return this.pos.x;
	}

	@Override
	public int updateY() {
		return this.pos.y;
	}

	@Override
	public boolean collide(ILoAssets assets) {
		return assets.collide(this);
	}

	@Override
	public boolean isTower() {
		return true;
	}
}

class Ship extends AAsset {
	Ship(Posn pos, double theta, int velocity, WorldImage image) {
		super(pos, theta, velocity, image);
	}

	Ship(Posn pos, double theta, WorldImage image) {
		this(pos, theta, Constants.SHIP_SPEED, image);
	}

	Ship(Posn pos, double theta) {
		this(pos, theta, Constants.SHIP_SPEED, Constants.SHIP_IMAGE);
	}

	@Override
	public IAsset move() {
		return new Ship(this.updatePos(), this.theta, this.image);
	}

	@Override
	public boolean collide(ILoAssets assets) {
		return assets.collide(this);
	}

	@Override
	public boolean isShip() {
		return true;
	}
}

class Bullet extends AAsset {
	int level;

	Bullet(Posn pos, double theta, int velocity, WorldImage image, int level) {
		super(pos, theta, velocity, image);

		this.level = level;
	}

	Bullet(Posn pos, double theta, WorldImage image, int level) {
		this(pos, theta, 8, image, level);
	}

	@Override
	public IAsset move() {
		return new Bullet(this.updatePos(), this.theta, this.image, this.level);
	}

	@Override
	public boolean collide(ILoAssets assets) {
		return assets.collide(this);
	}

	@Override
	public boolean isBullet() {
		return true;
	}

	@Override
	public ILoAssets explode() {
		return this.explodeHelper(this.level + 1, new MtLoBullets());
	}

	public ILoAssets explodeHelper(int acc, ILoAssets fragments) {
		if (acc == 0) {
			return fragments;
		} else {
			return this.explodeHelper(acc - 1, new ConsLoBullets(new Bullet(this.pos, 360 * acc / (this.level + 1),
					new CircleImage(Math.min((int) (this.image.getWidth() / 2) + Constants.BULLET_RADIUS_LEVEL_UP,
							Constants.MAX_BULLET_RADIUS), OutlineMode.SOLID, Constants.BULLET_COLOR),
					Math.min(this.level + 1, Constants.MAX_BULLET_LEVEL)), fragments));
		}
	}
}

class ExamplesAssets {
	IAsset t1 = new Tower(new Posn(500, 0), new RegularPolyImage(50, 4, OutlineMode.OUTLINE, Color.BLACK));
	IAsset s1 = new Ship(new Posn(400, 75), 180, new RegularPolyImage(20, 4, OutlineMode.OUTLINE, Color.RED));
	IAsset s2 = new Ship(new Posn(670, 320), 0, new RegularPolyImage(20, 4, OutlineMode.OUTLINE, Color.RED));
	IAsset b1 = new Bullet(new Posn(400, 75), 60, new RegularPolyImage(10, 4, OutlineMode.OUTLINE, Color.LIGHT_GRAY),
			1);
	IAsset b2 = new Bullet(new Posn(-200, -200), 60, Constants.BULLET_INITIAL_IMAGE, 1);

	boolean testMove(Tester t) {
		return t.checkExpect(t1.move(), t1) && t.checkExpect(s1.move(),
				new Ship(new Posn(396, 75), 180, new RegularPolyImage(20, 4, OutlineMode.OUTLINE, Color.RED)));
	}

	boolean testCollide(Tester t) {
		return t.checkExpect(s1.collide(s2), false) && t.checkExpect(b1.collide(s1), true);
	}

	boolean testIsOnScreen(Tester t) {
		return t.checkExpect(this.t1.isOnScreen(), true) && t.checkExpect(b2.isOnScreen(), false);
	}
}