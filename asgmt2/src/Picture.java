import tester.*;

interface IPicture {
	// compute the overall width of a picture
	int getWidth();

	// computes the number of single shapes involved in producing the final image
	int countShapes(int acc);

	// computes how deeply operations are nested in the construction of this picture
	int comboDepth(int acc);

	// should leave the entire image unchanged, except Beside combos, which should
	// have their two sub-images flippedshould leave the entire image unchanged,
	// except Beside combos, which should have their two sub-images flipped
	IPicture mirror();

	// produces a String representing the contents of this picture, where the recipe
	// for the picture has been expanded only depth times
	// For example, the pictureRecipe at depth 0 for the last example image above is
	// "doubled square on circle", at depth 2 is "beside(overlay(square, big
	// circle), overlay(square, big circle))", and at depth 3 or more is
	// "beside(overlay(square, scale(circle)), overlay(square, scale(circle)))".
	// Details: invoking pictureRecipe on a Combo produces its name if the given
	// depth is less than or equal to 0, and the formula of its mixture (at that
	// depth) otherwise.
	String pictureRecipe(int depth);

}

abstract class APicture implements IPicture {
	APicture() {

	}

	public IPicture mirror() {
		return this;
	}
}

class Shape extends APicture {
	String kind;
	int size;

	Shape(String kind, int size) {
		this.kind = kind;
		this.size = size;
	}

	public int getWidth() {
		return this.size;
	}

	public int countShapes(int acc) {
		return acc + 1;
	}

	public int comboDepth(int acc) {
		return acc;
	}

	public String pictureRecipe(int depth) {
		return this.kind;
	}
}

class Combo extends APicture {
	String name;
	IPicture operation;

	Combo(String name, IPicture operation) {
		this.name = name;
		this.operation = operation;
	}

	public int getWidth() {
		return this.operation.getWidth();
	}

	public int countShapes(int acc) {
		return this.operation.countShapes(acc);
	}

	public int comboDepth(int acc) {
		return this.operation.comboDepth(acc) + 1;
	}

	@Override
	public IPicture mirror() {
		return new Combo(this.name, this.operation.mirror());
	}

	public String pictureRecipe(int depth) {
		if (depth <= 0) {
			return this.name;
		} else {
			return this.operation.pictureRecipe(depth - 1);
		}
	}
}

abstract class AOperation implements IPicture {
	AOperation() {

	}
}

class Scale extends AOperation {
	IPicture picture;

	Scale(IPicture picture) {
		this.picture = picture;
	}

	public int getWidth() {
		return this.picture.getWidth() * 2;
	}

	public int countShapes(int acc) {
		return this.picture.countShapes(acc);
	}

	public int comboDepth(int acc) {
		return this.picture.comboDepth(acc);
	}

	public IPicture mirror() {
		return this;
	}

	public String pictureRecipe(int depth) {
		return String.format("scale(%s)", this.picture.pictureRecipe(depth));
	}
}

class Beside extends AOperation {
	IPicture picture1;
	IPicture picture2;

	Beside(IPicture picture1, IPicture picture2) {
		this.picture1 = picture1;
		this.picture2 = picture2;
	}

	public int getWidth() {
		return this.picture1.getWidth() + this.picture2.getWidth();
	}

	public int countShapes(int acc) {
		return this.picture1.countShapes(acc) + this.picture2.countShapes(acc);
	}

	public int comboDepth(int acc) {
		return Math.max(this.picture1.comboDepth(acc), this.picture2.comboDepth(acc));
	}

	public IPicture mirror() {
		return new Beside(this.picture2.mirror(), this.picture1.mirror());
	}

	public String pictureRecipe(int depth) {
		return String.format("beside(%s, %s)", this.picture1.pictureRecipe(depth), this.picture2.pictureRecipe(depth));
	}
}

class Overlay extends AOperation {
	IPicture picture1;
	IPicture picture2;

	Overlay(IPicture picture1, IPicture picture2) {
		this.picture1 = picture1;
		this.picture2 = picture2;
	}

	public int getWidth() {
		return Math.max(this.picture1.getWidth(), this.picture2.getWidth());
	}

	public int countShapes(int acc) {
		return this.picture1.countShapes(acc) + this.picture2.countShapes(acc);
	}

	public int comboDepth(int acc) {
		return Math.max(this.picture1.comboDepth(acc), this.picture2.comboDepth(acc));
	}

	public IPicture mirror() {
		return new Overlay(this.picture1.mirror(), this.picture2.mirror());
	}

	public String pictureRecipe(int depth) {
		return String.format("overlay(%s, %s)", this.picture1.pictureRecipe(depth), this.picture2.pictureRecipe(depth));
	}
}

class ExamplesPicture {
	IPicture circle = new Shape("circle", 20);
	IPicture square = new Shape("square", 30);
	IPicture bigcircle = new Combo("big circle", new Scale(circle));
	IPicture squareonbigcircle = new Combo("square on big circle", new Overlay(square, bigcircle));
	IPicture doubledsquareonbigcircle = new Combo("doubled square on big circle",
			new Beside(squareonbigcircle, squareonbigcircle));
	IPicture tripledsquareonbigcircle = new Combo("tripled square on big circle",
			new Beside(doubledsquareonbigcircle, squareonbigcircle));
	IPicture bigsquare = new Combo("big square", new Scale(square));
	IPicture bigcirclebesidebigsquare = new Combo("big circle beside big square", new Beside(bigcircle, bigsquare));
	IPicture squarebesidecircle = new Combo("square beside circle", new Beside(square, circle));
	IPicture squarebesidecircleinbigsquare = new Combo("square beside circle in big square",
			new Overlay(squarebesidecircle, bigsquare));
	IPicture bigcirclebesidesquarebesidecircleinbigsquare = new Combo(
			"big circle beside square beside circle in big square",
			new Beside(bigcircle, squarebesidecircleinbigsquare));

	boolean testGetWidth(Tester t) {
		return t.checkExpect(circle.getWidth(), 20) && t.checkExpect(square.getWidth(), 30)
				&& t.checkExpect(bigcircle.getWidth(), 40) && t.checkExpect(squareonbigcircle.getWidth(), 40)
				&& t.checkExpect(doubledsquareonbigcircle.getWidth(), 80)
				&& t.checkExpect(tripledsquareonbigcircle.getWidth(), 120);
	}

	boolean testCountShapes(Tester t) {
		return t.checkExpect(circle.countShapes(0), 1) && t.checkExpect(bigcircle.countShapes(0), 1)
				&& t.checkExpect(squareonbigcircle.countShapes(0), 2)
				&& t.checkExpect(doubledsquareonbigcircle.countShapes(0), 4);

	}

	boolean testCombodepth(Tester t) {
		return t.checkExpect(circle.comboDepth(0), 0) && t.checkExpect(bigcircle.comboDepth(0), 1)
				&& t.checkExpect(doubledsquareonbigcircle.comboDepth(0), 3);
	}

	boolean testMirror(Tester t) {
		return t.checkExpect(bigsquare.mirror(), bigsquare)
				&& t.checkExpect(bigcirclebesidebigsquare.mirror(),
						new Combo("big circle beside big square", new Beside(bigsquare, bigcircle)))
				&& t.checkExpect(bigcirclebesidesquarebesidecircleinbigsquare.mirror(),
						new Combo("big circle beside square beside circle in big square",
								new Beside(new Combo("square beside circle in big square", new Overlay(
										new Combo("square beside circle", new Beside(circle, square)), bigsquare)),
										bigcircle)));
	}

	boolean testPictureRecipe(Tester t) {
		return t.checkExpect(square.pictureRecipe(0), "square")
				&& t.checkExpect(bigsquare.pictureRecipe(0), "big square")
				&& t.checkExpect(bigsquare.pictureRecipe(1), "scale(square)")
				&& t.checkExpect(doubledsquareonbigcircle.pictureRecipe(0), "doubled square on big circle")
				&& t.checkExpect(doubledsquareonbigcircle.pictureRecipe(2),
						"beside(overlay(square, big circle), overlay(square, big circle))")
				&& t.checkExpect(doubledsquareonbigcircle.pictureRecipe(3),
						"beside(overlay(square, scale(circle)), overlay(square, scale(circle)))");
	}
}
