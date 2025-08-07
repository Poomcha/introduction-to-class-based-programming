package asgmt9;

import tester.*;

import java.util.ArrayList;
import java.util.Random;
import java.util.function.BiFunction;

import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;

class Cell {
	static int CELL_SIZE = 20;

	int x;
	int y;
	Color color;

	boolean flooded;

	Cell left;
	Cell top;
	Cell right;
	Cell bottom;

	Cell(int x, int y, Color color) {
		this.x = x;
		this.y = y;
		this.color = color;

		this.flooded = false;
	}

	Cell(int x, int y, Color color, boolean flooded) {
		this(x, y, color);

		this.flooded = flooded;
	}

	public boolean contains(Posn pos) {
		return pos.x > this.x - CELL_SIZE / 2 && pos.x < this.x + CELL_SIZE / 2 && pos.y > this.y - CELL_SIZE / 2
				&& pos.y < this.y + CELL_SIZE / 2;
	}

	public void flood(Color color, ArrayList<Cell> futureWorklist, ArrayList<Cell> currentWorklist) {
		if (this.left != null && !currentWorklist.contains(this.left) && !futureWorklist.contains(this.left)) {
			if (this.left.color == this.color)
				futureWorklist.add(this.left);
		}
		if (this.top != null && !currentWorklist.contains(this.top) && !futureWorklist.contains(this.top)) {
			if (this.top.color == this.color)
				futureWorklist.add(this.top);
		}
		if (this.right != null && !currentWorklist.contains(this.right) && !futureWorklist.contains(this.right)) {
			if (this.right.color == this.color)
				futureWorklist.add(this.right);
		}
		if (this.bottom != null && !currentWorklist.contains(this.bottom) && !futureWorklist.contains(this.bottom)) {
			if (this.bottom.color == this.color)
				futureWorklist.add(this.bottom);
		}

		this.color = color;
		this.flooded = true;
	}
}

class FloodItWorld extends World {
	static double TICK_RATE = 1.0 / 28.0;

	static int BOARD_SIZE = 22;

	static int BOARD_WIDTH = BOARD_SIZE * Cell.CELL_SIZE;
	static int BOARD_HEIGHT = BOARD_WIDTH;

	static int HUD_WIDTH = BOARD_WIDTH;
	static int HUD_HEIGHT = BOARD_WIDTH / 5;

	static int WIDTH = BOARD_WIDTH;
	static int HEIGHT = WIDTH + HUD_HEIGHT;

	static int FONT_SIZE = 18;
	static int MARGIN = 5;

	static int MAX_ATTEMPT = 2 * BOARD_SIZE;

	static ArrayList<Color> COLORS = new ArrayList<Color>();

	static Random RAND = new Random();

	ArrayList<ArrayList<Cell>> board;

	int score;

	boolean flooding;
	boolean win;

	Color currentFloodingColor;

	ArrayList<Cell> toFlood;

	FloodItWorld() {
		this.init();
	}

	// EFFECT: Initialize game
	public void init() {
		this.board = new ArrayList<ArrayList<Cell>>();

		this.initColors();
		this.initBoard();
		this.linkCells();

		this.flooding = false;
		this.win = false;

		this.currentFloodingColor = this.board.get(0).get(0).color;

		this.toFlood = new ArrayList<Cell>();
		this.toFlood.add(this.board.get(0).get(0));

		this.flood(this.currentFloodingColor);

		this.score = 0;
	}

	// EFFECT: Add base Colors to COLORS
	public void initColors() {
		COLORS.add(Color.BLACK);
		COLORS.add(Color.CYAN);
		COLORS.add(Color.GREEN);
		COLORS.add(Color.MAGENTA);
		COLORS.add(Color.RED);
		COLORS.add(Color.YELLOW);
	}

	// EFFECT: Initialize the board
	public void initBoard() {
		for (int rowIndex = 0; rowIndex < BOARD_SIZE; rowIndex++) {
			ArrayList<Cell> row = new ArrayList<Cell>();
			for (int columnIndex = 0; columnIndex < BOARD_SIZE; columnIndex++) {
				if (rowIndex == 0 && columnIndex == 0) {
					row.add(new Cell(this.getXByIndex(rowIndex), this.getYByIndex(columnIndex), this.randomColor(),
							true));
				} else {
					row.add(new Cell(this.getXByIndex(rowIndex), this.getYByIndex(columnIndex), this.randomColor()));
				}
			}
			this.board.add(row);
		}
	}

	// EFFECT: Link all cells
	public void linkCells() {
		for (int rowIndex = 0; rowIndex < BOARD_SIZE; rowIndex++) {
			for (int columnIndex = 0; columnIndex < BOARD_SIZE; columnIndex++) {
				Cell currentCell = this.board.get(rowIndex).get(columnIndex);
				// Link left
				if (columnIndex > 0) {
					currentCell.left = this.board.get(rowIndex).get(columnIndex - 1);
				}
				// Link top
				if (rowIndex > 0) {
					currentCell.top = this.board.get(rowIndex - 1).get(columnIndex);
				}
				// Link right
				if (columnIndex < BOARD_SIZE - 1) {
					currentCell.right = this.board.get(rowIndex).get(columnIndex + 1);
				}
				// Link bottom
				if (rowIndex < BOARD_SIZE - 1) {
					currentCell.bottom = this.board.get(rowIndex + 1).get(columnIndex);
				}
			}
		}
	}

	// Determines X Cell position by rowIndex
	public int getXByIndex(int rowIndex) {
		return rowIndex * Cell.CELL_SIZE + (Cell.CELL_SIZE / 2);
	}

	// Determines Y Cell position by columnIndex
	public int getYByIndex(int columnIndex) {
		return columnIndex * Cell.CELL_SIZE + (Cell.CELL_SIZE / 2);
	}

	// Return a random Color from COLORS
	public Color randomColor() {
		return COLORS.get(RAND.nextInt(COLORS.size()));
	}

	@Override
	public WorldScene makeScene() {
		WorldScene scene = new WorldScene(WIDTH, HEIGHT);

		this.addHUD(scene);
		this.render(scene);

		if (this.isAllFlooded() && this.score < MAX_ATTEMPT) {
			this.win = true;
			this.showResult(scene, this.win);
		}
		if (this.score >= MAX_ATTEMPT && !this.win) {
			this.showResult(scene, this.win);
		}

		return scene;
	}

	public void addHUD(WorldScene scene) {
		WorldImage hudContainer = new RectangleImage(HUD_WIDTH, HUD_HEIGHT, OutlineMode.OUTLINE, Color.BLACK)
				.movePinhole(-HUD_WIDTH / 2, -HUD_HEIGHT / 2);
		WorldImage rules = new TextImage("Click colors to flood the board!", FONT_SIZE, Color.BLACK);
		WorldImage score = new TextImage(String.format("%d / %d", this.score, MAX_ATTEMPT), FONT_SIZE, Color.BLACK);
		WorldImage reset = new TextImage("(press 'r' to reset the game)", FONT_SIZE, Color.BLACK);

		scene.placeImageXY(hudContainer, 0, BOARD_HEIGHT);
		scene.placeImageXY(rules.movePinhole(-rules.getWidth() / 2, -rules.getHeight() / 2), MARGIN,
				BOARD_HEIGHT + MARGIN);
		scene.placeImageXY(score.movePinhole(score.getWidth() / 2, -score.getHeight() / 2), HUD_WIDTH - MARGIN,
				BOARD_HEIGHT + MARGIN);
		scene.placeImageXY(reset.movePinhole(-reset.getWidth() / 2, reset.getHeight() / 2), MARGIN, HEIGHT - MARGIN);
	}

	public void render(WorldScene scene) {
		for (ArrayList<Cell> row : this.board) {
			for (Cell c : row) {
				scene.placeImageXY(new RegularPolyImage(Cell.CELL_SIZE, 4, OutlineMode.SOLID, c.color), c.x, c.y);
			}
		}
	}

	@Override
	public void onMouseClicked(Posn pos) {
		if (pos.x < 0 || pos.x > BOARD_WIDTH || pos.y < 0 || pos.y > BOARD_HEIGHT || this.flooding) {
			return;
		}

		Posn cellPosition = this.getCellIndexByPos(pos);
		this.currentFloodingColor = this.board.get(cellPosition.x).get(cellPosition.y).color;

		Cell rootCell = this.board.get(0).get(0);

		if (this.currentFloodingColor == rootCell.color) {
			return;
		}

		this.score = this.score + 1;

		this.toFlood.add(rootCell);

		this.flooding = true;
	}

	public Posn getCellIndexByPos(Posn pos) {
		for (int rowIndex = 0; rowIndex < BOARD_SIZE; rowIndex++) {
			for (int columnIndex = 0; columnIndex < BOARD_SIZE; columnIndex++) {
				if (this.board.get(rowIndex).get(columnIndex).contains(pos)) {
					return new Posn(rowIndex, columnIndex);
				}
			}
		}
		return new Posn(0, 0);
	}

	// EFFECT: Change color and status for Cells to flood
	public void flood(Color color) {
		ArrayList<Cell> worklist = new ArrayList<Cell>();

		if (this.toFlood.isEmpty()) {
			this.flooding = false;
			return;
		}

		for (Cell c : this.toFlood) {
			c.flood(this.currentFloodingColor, worklist, this.toFlood);
		}
		this.toFlood.clear();
		this.toFlood.addAll(worklist);
	}

	@Override
	public void onTick() {
		if (this.flooding) {
			this.flood(currentFloodingColor);
		}
	}

	@Override
	public void onKeyEvent(String key) {
		if (key.equals("r")) {
			this.init();
		}
	}

	public boolean isAllFlooded() {
		boolean isAllFlooded = true;
		for (int rowIndex = 0; rowIndex < BOARD_SIZE; rowIndex++) {
			for (int columnIndex = 0; columnIndex < BOARD_SIZE; columnIndex++) {
				isAllFlooded = isAllFlooded
						&& this.board.get(0).get(0).color == this.board.get(rowIndex).get(columnIndex).color;
			}
		}
		return isAllFlooded;
	}

	public void showResult(WorldScene scene, boolean victory) {
		String result = "";
		if (victory) {
			result = result.concat("You Win!");
		} else {
			result = result.concat("You Lose!");
		}
		scene.placeImageXY(new TextImage(result, 48, Color.WHITE), BOARD_WIDTH / 2, BOARD_HEIGHT / 2);
	}
}

class ExamplesFloodIt {
	void testFloodIt(Tester t) {
		FloodItWorld floodIt = new FloodItWorld();

		floodIt.bigBang(FloodItWorld.WIDTH, FloodItWorld.HEIGHT, FloodItWorld.TICK_RATE);
	}
}
