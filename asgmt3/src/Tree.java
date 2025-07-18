import tester.*; // The tester library
import javalib.worldimages.*; // images, like RectangleImage or OverlayImages
import javalib.funworld.*; // the abstract World class and the big-bang library
import javalib.worldcanvas.WorldCanvas;

import java.awt.Color; // general colors (as triples of red,green,blue values)
						// and predefined colors (Color.RED, Color.GRAY, etc.)

interface ITree {
	WorldImage draw();

	WorldImage placePinhole(WorldImage img, double theta);

	boolean isDrooping();

	ITree combine(int leftLength, int rightLength, double leftTheta, double rightTheta, ITree other);

	ITree rotate(double theta);

	double getWidth();
}

abstract class ATree implements ITree {
	public ITree combine(int leftLength, int rightLength, double leftTheta, double rightTheta, ITree other) {
		return new Branch(leftLength, rightLength, leftTheta, rightTheta, this.rotate(leftTheta),
				other.rotate(rightTheta));
	}

	public double getWidth() {
		return this.draw().getWidth();
	}
}

class Leaf extends ATree {
	int size; // represents the radius of the leaf
	Color color; // the color to draw it

	Leaf(int size, Color color) {
		this.size = size;
		this.color = color;
	}

	public WorldImage draw() {
		return new CircleImage(this.size, OutlineMode.OUTLINE, this.color);
	}

	public WorldImage placePinhole(WorldImage img, double theta) {
		return img.movePinholeTo(new Posn((int) Math.round(img.getWidth() * Math.cos(theta) / 2),
				(int) Math.round(img.getHeight() * Math.sin(theta) / 2)));
	}

	public boolean isDrooping() {
		return false;
	}

	public ITree rotate(double theta) {
		return this;
	}
}

class Stem extends ATree {
	// How long this stick is
	int length;
	// The angle (in degrees) of this stem, relative to the +x axis
	double theta;
	// The rest of the tree
	ITree tree;

	Stem(int length, double theta, ITree tree) {
		this.length = length;
		this.theta = Math.toRadians(180 - theta);
		this.tree = tree;
	}

	public WorldImage draw() {
		return new FrameImage(
				this.placePinhole(
						new OverlayImage(this.tree.placePinhole(this.tree.draw(), this.theta),
								new VisiblePinholeImage(
										new LineImage(
												new Posn((int) Math.round(this.length * Math.cos(this.theta)),
														(int) Math.round(this.length * Math.sin(this.theta))),
												Color.BLACK).movePinhole(-this.length / 2 * Math.cos(this.theta),
														-this.length / 2 * Math.sin(this.theta)))),
						this.theta));
	}

	public WorldImage placePinhole(WorldImage img, double theta) {
		return new VisiblePinholeImage(
				img.movePinhole(this.length * Math.cos(this.theta), this.length * Math.sin(this.theta)));

	}

	public boolean isDrooping() {
		return this.theta < 0 || this.tree.isDrooping();
	}

	public ITree rotate(double theta) {
		return new Stem(this.length, theta, this.tree);
	}
}

class Branch extends ATree {
	// How long the left and right branches are
	int leftLength;
	int rightLength;
	// The angle (in degrees) of the two branches, relative to the +x axis,
	double leftTheta;
	double rightTheta;
	// The remaining parts of the tree
	ITree left;
	ITree right;

	Branch(int leftLength, int rightLength, double leftTheta, double rightTheta, ITree left, ITree right) {
		this.leftLength = leftLength;
		this.rightLength = rightLength;
		this.leftTheta = leftTheta;
		this.rightTheta = rightTheta;
		this.left = left;
		this.right = right;
	}

	public WorldImage draw() {
		return new OverlayImage(new FrameImage(new Stem(this.leftLength, this.leftTheta, this.left).draw()),
				new FrameImage(new Stem(this.rightLength, this.rightTheta, this.right).draw()));
	}

	public WorldImage placePinhole(WorldImage img, double theta) {
		return img;
	}

	public boolean isDrooping() {
		return (this.leftTheta > 180 || this.rightTheta > 180) || this.left.isDrooping() || this.right.isDrooping();
	}

	public ITree rotate(double theta) {
		return new Branch(this.leftLength, this.rightLength, theta + (this.leftTheta - this.rightTheta) / 2, theta - (this.leftTheta - this.rightTheta) / 2, this.left,
				this.right);
	}
}

class ExamplesTree {
	ITree leaf1 = new Leaf(30, Color.BLUE);
	ITree stem1 = new Stem(40, 45, leaf1);
	ITree stem2 = new Stem(40, 30, leaf1);
	ITree stem3 = new Stem(40, 135, leaf1);
	ITree stem4 = new Stem(30, 290, new Leaf(10, Color.RED));
	ITree tree1 = new Branch(30, 30, 135, 40, new Leaf(10, Color.RED), new Leaf(15, Color.BLUE));
	ITree stem5 = new Stem(40, 90, tree1);
	ITree tree2 = new Branch(30, 30, 115, 65, new Leaf(15, Color.GREEN), new Leaf(8, Color.ORANGE));
	ITree tree3 = new Branch(40, 70, 150, 30, tree1, tree2);
	ITree tree4 = tree1.combine(40, 50, 150, 30, tree2);

	boolean testDrawTree(Tester t) {
		WorldCanvas c = new WorldCanvas(500, 500);
		WorldScene s = new WorldScene(500, 500);
		return c.drawScene(s.placeImageXY(tree4.draw(), 250, 250)) && c.show();
	}

	boolean testIsDrooping(Tester t) {
		return t.checkExpect(tree4.isDrooping(), true);
	}
}