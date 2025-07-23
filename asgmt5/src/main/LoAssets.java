package main;

import javalib.funworld.WorldScene;
import javalib.worldimages.Posn;

import java.util.Random;

interface ILoAssets {
	// move all assets
	ILoAssets move();

	// determines if an asset collide with this list of asset
	boolean collide(IAsset asset);

	// return a WorldScene of the list
	WorldScene render(WorldScene scene);

	// handle collision with another list
	ILoAssets handleCollision(ILoAssets other);

	// return length of a list
	int length();

	// append a list to another
	ILoAssets append(ILoAssets other);

	// return true if list is empty
	boolean isMt();

	// remove off screen assets from a list
	ILoAssets removeOffScreen();
}

abstract class MtLoAssets implements ILoAssets {
	MtLoAssets() {

	}

	abstract public ILoAssets move();

	public boolean collide(IAsset asset) {
		return false;
	}

	public WorldScene render(WorldScene scene) {
		return scene;
	}

	abstract public ILoAssets handleCollision(ILoAssets other);

	public int length() {
		return 0;
	}

	public ILoAssets append(ILoAssets other) {
		return other;
	}

	public boolean isMt() {
		return true;
	}

	abstract public ILoAssets removeOffScreen();
}

abstract class ConsLoAssets implements ILoAssets {
	IAsset first;
	ILoAssets rest;

	ConsLoAssets(IAsset first, ILoAssets rest) {
		this.first = first;
		this.rest = rest;
	}

	abstract public ILoAssets move();

	public boolean collide(IAsset asset) {
		if (this.first.collide(asset)) {
			return true;
		} else {
			return this.rest.collide(asset);
		}
	}

	public WorldScene render(WorldScene scene) {
		return this.first.render(this.rest.render(scene));
	}

	abstract public ILoAssets handleCollision(ILoAssets other);

	public int length() {
		return 1 + this.rest.length();
	}

	public boolean isMt() {
		return false;
	}

	abstract public ILoAssets removeOffScreen();
}

interface ILoShips {

}

class MtLoShips extends MtLoAssets implements ILoShips {
	MtLoShips() {

	}

	public ILoAssets move() {
		return new MtLoShips();
	}

	public ILoAssets handleCollision(ILoAssets bullets) {
		return new MtLoShips();
	}

	public ILoAssets removeOffScreen() {
		return new MtLoShips();
	}
}

class ConsLoShips extends ConsLoAssets implements ILoShips {
	ConsLoShips(IAsset first, ILoAssets rest) {
		super(first, rest);

		if (!first.isShip()) {
			throw new IllegalArgumentException();
		}
	}

	public ILoAssets move() {
		return new ConsLoShips(this.first.move(), this.rest.move());
	}

	public ILoAssets spawn() {
		return this.spawnHelper(new Random().nextInt(1, 4), this);
	}

	public ILoAssets spawnHelper(int occurences, ILoAssets spawns) {
		if (occurences == 0) {
			return spawns;
		} else {
			Posn randomShipPos = Utils.randomShipPos(Constants.MIN_HEIGHT_SHIP_SPAWN, Constants.MAX_HEIGHT_SHIP_SPAWN);
			double theta = (randomShipPos.x / Constants.WIDTH) * 180.0;
			return this.spawnHelper(occurences - 1, new ConsLoShips(new Ship(randomShipPos, theta), spawns));
		}
	}

	public ILoAssets handleCollision(ILoAssets bullets) {
		if (this.first.collide(bullets)) {
			return this.rest.handleCollision(bullets);
		} else {
			return new ConsLoShips(this.first, this.rest.handleCollision(bullets));
		}
	}

	public ILoAssets append(ILoAssets other) {
		return new ConsLoShips(this.first, this.rest.append(other));
	}

	public ILoAssets removeOffScreen() {
		if (this.first.isOnScreen()) {
			return new ConsLoShips(this.first, this.rest.removeOffScreen());
		} else {
			return this.rest.removeOffScreen();
		}
	}
}

interface ILoBullets {

}

class MtLoBullets extends MtLoAssets implements ILoBullets {
	MtLoBullets() {

	}

	public ILoAssets move() {
		return new MtLoBullets();
	}

	public ILoAssets handleCollision(ILoAssets ships) {
		return new MtLoBullets();
	}

	public ILoAssets removeOffScreen() {
		return new MtLoBullets();
	}
}

class ConsLoBullets extends ConsLoAssets implements ILoBullets {
	ConsLoBullets(IAsset first, ILoAssets rest) {
		super(first, rest);

		if (!first.isBullet()) {
			throw new IllegalArgumentException();
		}
	}

	public ILoAssets move() {
		return new ConsLoBullets(this.first.move(), this.rest.move());
	}

	public ILoAssets handleCollision(ILoAssets ships) {
		if (this.first.collide(ships)) {
			return this.first.explode().append(this.rest.handleCollision(ships));
		} else {
			return new ConsLoBullets(this.first, this.rest.handleCollision(ships));
		}
	}

	public ILoAssets append(ILoAssets other) {
		return new ConsLoBullets(this.first, this.rest.append(other));
	}

	public ILoAssets removeOffScreen() {
		if (this.first.isOnScreen()) {
			return new ConsLoBullets(this.first, this.rest.removeOffScreen());
		} else {
			return this.rest.removeOffScreen();
		}
	}
}

class ExamplesLoAssets {

}
