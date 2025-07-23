package main;

import tester.*;

import javalib.worldimages.*;
import javalib.funworld.*;
import java.awt.Color;

class NBullets extends World {
	int WIDTH;
	int HEIGHT;

	int currentTick;

	int bullets;

	boolean welcomeScreen;

	Assets assets;

	NBullets(int width, int height, int currentTick, int bullets, Assets assets, boolean welcomeScreen) {
		if (bullets < 0) {
			throw new IllegalArgumentException("NotEnoughBulletsException");
		}
		this.WIDTH = width;
		this.HEIGHT = height;

		this.currentTick = currentTick;

		this.bullets = bullets;

		this.assets = assets;

		this.welcomeScreen = welcomeScreen;
	}

	NBullets(int currentTick, int bullets, Assets assets, boolean welcomeScreen) {
		this(Constants.WIDTH, Constants.HEIGHT, currentTick, bullets, assets, welcomeScreen);
	}

	NBullets(int bullets) {
		this(Constants.WIDTH, Constants.HEIGHT, 0, bullets, new Assets(), true);
	}

	@Override
	public WorldScene makeScene() {
		WorldScene scene = new WorldScene(this.WIDTH, this.HEIGHT);

		if (this.welcomeScreen) {
			scene = this.addWelcomeScreen(scene);
		} else {
			scene = this.addHUD(scene);
			scene = this.renderAssets(scene);
		}

		return scene;
	}

	public WorldScene addWelcomeScreen(WorldScene scene) {
		return scene.placeImageXY(new AboveImage(new TextImage("NBullets", Constants.FONT_COLOR),
				new TextImage("Press enter to start.", Constants.FONT_COLOR)), WIDTH / 2, HEIGHT / 2);
	}

	public WorldScene addHUD(WorldScene scene) {
		WorldImage bulletsRaw = new TextImage(String.format("Bullets: %d", this.bullets), Constants.FONT_COLOR);
		WorldImage bullets = bulletsRaw.movePinhole(-bulletsRaw.getWidth() - 20, -bulletsRaw.getHeight() - 5);
		WorldImage scoreRaw = new TextImage(String.format("Score: %d", this.assets.getScore()), Constants.FONT_COLOR);
		WorldImage score = scoreRaw.movePinhole(scoreRaw.getWidth() + 20, -scoreRaw.getHeight() - 5);

		return scene.placeImageXY(bullets, 0, 0).placeImageXY(score, this.WIDTH, 0);
	}

	public WorldScene renderAssets(WorldScene scene) {
		return assets.render(scene);
	}

	@Override
	public NBullets onTick() {
		if (this.welcomeScreen) {
			return this;
		} else {
			return this.handleSpawn().handleMove().handleCollision().handleOffScreen().incrementTick();
		}
	}

	public NBullets handleSpawn() {
		if (this.currentTick % 28 == 0) {
			return new NBullets(this.currentTick, this.bullets, this.assets.spawn(), false);
		} else {
			return this;
		}
	}

	public NBullets handleMove() {
		return new NBullets(this.currentTick, this.bullets, this.assets.move(), false);
	}

	public NBullets handleCollision() {
		return new NBullets(this.currentTick, this.bullets, this.assets.handleCollision(), false);
	}

	public NBullets handleOffScreen() {
		return new NBullets(this.currentTick, this.bullets, this.assets.removeOffScreen(), false);
	}

	public NBullets incrementTick() {
		return new NBullets(this.currentTick + 1, this.bullets, this.assets, false);
	}

	public NBullets onKeyEvent(String key) {
		if (key.equals("enter")) {
			if (this.welcomeScreen) {
				return new NBullets(0, this.bullets, this.assets, false);
			}
		}
		if (key.equals(" ") && !this.welcomeScreen) {
			return new NBullets(this.currentTick, this.bullets - 1, this.assets.fire(), false);
		}
		return this;
	}

	// Check to see if we need to end the game.
	@Override
	public WorldEnd worldEnds() {
		if (this.bullets == 0 && this.assets.bullets.isMt()) {
			return new WorldEnd(true, this.makeEndScene());
		} else {
			return new WorldEnd(false, this.makeEndScene());
		}
	}

	public WorldScene makeEndScene() {
		WorldScene endScene = new WorldScene(this.WIDTH, this.HEIGHT);
		return this
				.addHUD(endScene.placeImageXY(new TextImage("Game Over", Color.red), this.WIDTH / 2, this.HEIGHT / 2));

	}
}

class ExamplesNBullets {
	boolean testNBullets(Tester t) {
		NBullets nBullets = new NBullets(1);

		return nBullets.bigBang(Constants.WIDTH, Constants.HEIGHT, Constants.TICK_RATE);
	}
}
