package asgmt10;

import java.util.ArrayList;
import java.util.HashMap;

import tester.*;
import javalib.impworld.*;
import java.awt.Color;
import javalib.worldimages.*;
import structures.Edge;
import structures.Graph;
import structures.List;
import structures.Vertex;

class Cell {
	static int CELL_WIDTH = 10;
	static int CELL_HEIGHT = 10;

	Color color;

	boolean visited;

	boolean top;
	boolean right;
	boolean bottom;
	boolean left;

	Cell(Color color, boolean visited, boolean top, boolean right, boolean bottom, boolean left) {
		this.color = color;
		this.visited = visited;
		this.top = top;
		this.right = right;
		this.bottom = bottom;
		this.left = left;
	}

	Cell(Color color) {
		this(color, false, false, false, false, false);
	}

	Cell() {
		this(Color.WHITE, false, false, false, false, false);
	}

	public WorldImage renderCell() {
		WorldImage cell = new RegularPolyImage((double) CELL_WIDTH, 4, OutlineMode.SOLID, this.color)
				.movePinhole(-CELL_WIDTH / 2, -CELL_HEIGHT / 2);

		return cell;
	}
}

class Separator {
	static int SEPARATOR_WIDTH = Cell.CELL_WIDTH / 5;
	static WorldImage H_FULL_SEPARATOR = new RectangleImage(Cell.CELL_WIDTH, SEPARATOR_WIDTH, OutlineMode.SOLID,
			Color.GRAY).movePinhole(-Cell.CELL_WIDTH / 2, -SEPARATOR_WIDTH / 2);
	static WorldImage V_FULL_SEPARATOR = new RectangleImage(SEPARATOR_WIDTH, Cell.CELL_HEIGHT, OutlineMode.SOLID,
			Color.GRAY).movePinhole(-SEPARATOR_WIDTH / 2, -Cell.CELL_HEIGHT / 2);
	static WorldImage H_MTY_SEPARATOR = new RectangleImage(Cell.CELL_WIDTH, SEPARATOR_WIDTH, OutlineMode.SOLID,
			Color.WHITE).movePinhole(-Cell.CELL_WIDTH / 2, -SEPARATOR_WIDTH / 2);
	static WorldImage V_MTY_SEPARATOR = new RectangleImage(SEPARATOR_WIDTH, Cell.CELL_HEIGHT, OutlineMode.SOLID,
			Color.WHITE).movePinhole(-SEPARATOR_WIDTH / 2, -Cell.CELL_HEIGHT / 2);
}

public class Main extends World {
	int width; // Number of cells on width
	int height;// Number of cells on height

	int boardWidth; // Number of cells + V separators
	int boardHeight;// Number of cells + H separators

	public int wWidth; // Window width
	public int wHeight;// Window height

	List<Edge<Integer>> maze;
	ArrayList<ArrayList<WorldImage>> board;

	Main(int width, int height) {
		this.width = width;
		this.height = height;

		this.boardWidth = 2 * width - 1;
		this.boardHeight = 2 * height - 1;

		this.wWidth = width * (Cell.CELL_WIDTH + Separator.SEPARATOR_WIDTH) + Separator.SEPARATOR_WIDTH;
		this.wHeight = height * (Cell.CELL_HEIGHT + Separator.SEPARATOR_WIDTH) + Separator.SEPARATOR_WIDTH;

		this.board = new ArrayList<ArrayList<WorldImage>>();

		this.maze = new Maze(width, height).getMaze();

		this.init();
		this.generate();

//		this.graph = this.maze
	}

	// EFFECT: initialize board
	public void init() {
		for (int i = 0; i < this.boardHeight; i++) {
			this.board.add(new ArrayList<WorldImage>());
			for (int j = 0; j < this.boardWidth; j++) {
				// Place Cell
				if ((i % 2 == 0) && (j % 2 == 0)) {
					// first cell
					if (i == 0 && j == 0) {
						this.board.get(i).add(new Cell(Color.MAGENTA).renderCell());
					}
					// last cell
					else if (i == this.boardHeight - 1 && j == this.boardWidth - 1) {
						this.board.get(i).add(new Cell(Color.ORANGE).renderCell());
					} else {
						this.board.get(i).add(new Cell().renderCell());
					}

				}
				// Place H Sep
				if (!(i % 2 == 0) && (j % 2 == 0)) {
					this.board.get(i).add(Separator.H_FULL_SEPARATOR);
				}
				// Place V Sep
				if ((i % 2 == 0) && !(j % 2 == 0)) {
					this.board.get(i).add(Separator.V_FULL_SEPARATOR);
				}
				// Place null for convenience
				if (!(i % 2 == 0) && !(j % 2 == 0)) {
					this.board.get(i).add(null);
				}
			}
		}
	}

	@Override
	public WorldScene makeScene() {
		WorldScene scene = new WorldScene(this.wWidth, this.wHeight);

		this.render(scene);

		return scene;
	}

	public void render(WorldScene scene) {
		this.frame(scene);
		this.renderMaze(scene);
	}

	public void frame(WorldScene scene) {
		WorldImage hFrame = new RectangleImage(this.wWidth, Separator.SEPARATOR_WIDTH, OutlineMode.SOLID, Color.GRAY)
				.movePinhole(-this.wWidth / 2, -Separator.SEPARATOR_WIDTH / 2);
		WorldImage vFrame = new RotateImage(hFrame, 90.0);

		scene.placeImageXY(hFrame, 0, 0);
		scene.placeImageXY(hFrame, 0, this.wHeight - Separator.SEPARATOR_WIDTH);
		scene.placeImageXY(vFrame, Separator.SEPARATOR_WIDTH, 0);
		scene.placeImageXY(vFrame, this.wWidth, 0);
	}

	public void renderMaze(WorldScene scene) {
		for (int i = 0; i < this.boardHeight; i++) {
			for (int j = 0; j < this.boardWidth; j++) {
				WorldImage img = this.board.get(i).get(j);
				// Place Cell
				if ((i % 2 == 0) && (j % 2 == 0)) {
					scene.placeImageXY(img, ((j / 2) + 1) * Separator.SEPARATOR_WIDTH + (j / 2) * Cell.CELL_WIDTH,
							((i / 2) + 1) * Separator.SEPARATOR_WIDTH + (i / 2) * Cell.CELL_HEIGHT);
				}
				// Place H Sep
				if (!(i % 2 == 0) && (j % 2 == 0)) {
					scene.placeImageXY(img,
							(j / 2) * (Cell.CELL_WIDTH + Separator.SEPARATOR_WIDTH) + Separator.SEPARATOR_WIDTH,
							((i / 2) + 1) * (Cell.CELL_HEIGHT + Separator.SEPARATOR_WIDTH));
				}
				// Place V Sep
				if ((i % 2 == 0) && !(j % 2 == 0)) {
					scene.placeImageXY(img, ((j / 2) + 1) * (Cell.CELL_WIDTH + Separator.SEPARATOR_WIDTH),
							(i / 2) * (Cell.CELL_HEIGHT + Separator.SEPARATOR_WIDTH) + Separator.SEPARATOR_WIDTH);
				}
				// Place Square
				if (!(i % 2 == 0) && !(j % 2 == 0)) {
					scene.placeImageXY(
							new RegularPolyImage((double) Separator.SEPARATOR_WIDTH, 4, OutlineMode.SOLID, Color.GRAY)
									.movePinhole(-Separator.SEPARATOR_WIDTH / 2, -Separator.SEPARATOR_WIDTH / 2),
							(j / 2) * (Cell.CELL_WIDTH + Separator.SEPARATOR_WIDTH) + Cell.CELL_WIDTH
									+ Separator.SEPARATOR_WIDTH,
							((i / 2) + 1) * (Cell.CELL_HEIGHT + Separator.SEPARATOR_WIDTH));
				}
			}
		}
	}

	// EFFECT: Generate maze on board
	public void generate() {
		HashMap<String, Vertex<Integer>> hmVertices = new HashMap<String, Vertex<Integer>>();
		List<Vertex<Integer>> lVertices = new List<Vertex<Integer>>();

		for (Edge<Integer> e : this.maze) {
			// Maze generation
			Posn fromPos = this.convertPosFromString(e.from.name);
			Posn toPos = this.convertPosFromString(e.to.name);

			Posn edgePos = new Posn(fromPos.x + toPos.x, fromPos.y + toPos.y);

			// Vertical => H Separator
			if (fromPos.x == toPos.x) {
				this.board.get(edgePos.x).set(edgePos.y, Separator.H_MTY_SEPARATOR);
			}
			// Horizontal => V Separator
			if (fromPos.y == toPos.y) {
				this.board.get(edgePos.x).set(edgePos.y, Separator.V_MTY_SEPARATOR);
			}
		}
	}

	public Posn convertPosFromString(String pos) {
		return new Posn(Integer.parseInt(pos.split("_")[0]), Integer.parseInt(pos.split("_")[1]));
	}
}

class ExamplesMain {
	void testMain(Tester t) {
		int width = 4;
		int height = 4;
		Main maze = new Main(width, height);

		maze.bigBang(maze.wWidth, maze.wHeight);
	}
}
