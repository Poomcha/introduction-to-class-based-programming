package main;

import java.util.Random;

import javalib.funworld.WorldScene;
import javalib.worldimages.Posn;

class Assets {
	IAsset tower;
	ILoAssets ships;
	ILoAssets bullets;

	int fallenShips;

	Assets(IAsset tower, ILoAssets ships, ILoAssets bullets, int fallenShips) {
		this.tower = tower;
		this.ships = ships;
		this.bullets = bullets;

		this.fallenShips = fallenShips;
	}

	int getScore() {
		return this.fallenShips;
	}

	Assets(ILoAssets ships, ILoAssets bullets, int fallenShips) {
		this(new Tower(new Posn(Constants.WIDTH / 2, Constants.HEIGHT - Constants.TOWER_HEIGHT / 2),
				Constants.TOWER_IMAGE), ships, bullets, fallenShips);
	}

	Assets() {
		this(new MtLoShips(), new MtLoBullets(), 0);
	}

	public Assets move() {
		return new Assets(this.ships.move(), this.bullets.move(), this.fallenShips);
	}

	public WorldScene render(WorldScene scene) {
		return tower.render(ships.render(bullets.render(scene)));
	}

	public Assets fire() {
		return new Assets(this.ships, new ConsLoBullets(new Bullet(Constants.BULLET_INITIAL_POS,
				Constants.BULLET_INITIAL_THETA, Constants.BULLET_INITIAL_IMAGE, 1), this.bullets), this.fallenShips);
	}

	public Assets spawn() {
		return new Assets(this.spawnHelper(new Random().nextInt(1, 4), this.ships), this.bullets, this.fallenShips);
	}

	public ILoAssets spawnHelper(int occurences, ILoAssets ships) {
		if (occurences == 0) {
			return ships;
		} else {
			Posn randomShipPos = Utils.randomShipPos(Constants.MIN_HEIGHT_SHIP_SPAWN, Constants.MAX_HEIGHT_SHIP_SPAWN);
			double theta = (randomShipPos.x / Constants.WIDTH) * 180.0;
			return this.spawnHelper(occurences - 1, new ConsLoShips(new Ship(randomShipPos, theta), ships));
		}
	}

	public Assets handleCollision() {
		ILoAssets newShips = this.ships.handleCollision(this.bullets);
		ILoAssets newBullets = this.bullets.handleCollision(this.ships);
		int fallenShips = this.fallenShips + this.ships.length() - newShips.length();

		return new Assets(newShips, newBullets, fallenShips);
	}
	
	public Assets removeOffScreen() {
		return new Assets(this.ships.removeOffScreen(), this.bullets.removeOffScreen(), this.fallenShips);
	}
}
