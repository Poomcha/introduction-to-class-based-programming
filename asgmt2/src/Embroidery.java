import tester.*;

class EmbroideryPiece {
	String name;
	IMotif motif;

	EmbroideryPiece(String name, IMotif motif) {
		this.name = name;
		this.motif = motif;
	}

	public double averageDifficulty() {
		return this.motif.averageDifficulty();
	}

	public String embroideryInfo() {
		return this.name + ": " + this.motif.embroideryInfo() + ".";
	}
}

interface IMotif {
	// compute the average difficulty of a motif
	double averageDifficulty();

	// compute the list of all stitch name as a string
	String embroideryInfo();
}

abstract class AMotif implements IMotif {
	String description;
	double difficulty; // double between 0 and 5

	AMotif(String description, double difficulty) {
		this.description = description;
		this.difficulty = difficulty;
	}

	public double averageDifficulty() {
		return this.difficulty();
	}

	public double difficulty() {
		return this.difficulty;
	}
}

class CrossStitchMotif extends AMotif {
	CrossStitchMotif(String description, double difficulty) {
		super(description, difficulty);
	}

	public String embroideryInfo() {
		return this.description + " (cross stitch)";
	}
}

class ChainStitchMotif extends AMotif {
	ChainStitchMotif(String description, double difficulty) {
		super(description, difficulty);
	}

	public String embroideryInfo() {
		return this.description + " (chain stitch)";
	}
}

class GroupMotif implements IMotif {
	String description;
	ILoMotif motifs;

	GroupMotif(String description, ILoMotif motifs) {
		this.description = description;
		this.motifs = motifs;
	}

	public double averageDifficulty() {
		return this.motifs.averageDifficulty(0, 0);
	}

	public String embroideryInfo() {
		return this.motifs.embroideryInfo();
	}
}

interface ILoMotif {
	// compute average difficulty of the motifs
	double averageDifficulty(int motifs, double difficulty);

	// compute motifs name as a string
	String embroideryInfo();

	//
	boolean isMt();
}

class MtLoMotif implements ILoMotif {
	MtLoMotif() {

	}

	public double averageDifficulty(int motifs, double difficulty) {
		if (motifs == 0) {
			return 0;
		} else {
			return difficulty / motifs;
		}
	}

	public String embroideryInfo() {
		return "";
	}

	public boolean isMt() {
		return true;
	}
}

class ConsLoMotif implements ILoMotif {
	IMotif first;
	ILoMotif rest;

	ConsLoMotif(IMotif first, ILoMotif rest) {
		this.first = first;
		this.rest = rest;
	}

	public double averageDifficulty(int motifs, double difficulty) {
		return this.rest.averageDifficulty(motifs + 1, difficulty + this.first.averageDifficulty());
	}

	public String embroideryInfo() {
		if (this.rest.isMt()) {
			return this.first.embroideryInfo() + this.rest.embroideryInfo();
		} else {
			return this.first.embroideryInfo() + ", " + this.rest.embroideryInfo();

		}
	}

	public boolean isMt() {
		return false;
	}
}

class ExamplesEmbroidery {
	IMotif daisy = new CrossStitchMotif("daisy", 3.2);
	IMotif poppy = new ChainStitchMotif("poppy", 4.75);
	IMotif rose = new CrossStitchMotif("rose", 5.0);
	ILoMotif flowerGroup = new ConsLoMotif(rose, new ConsLoMotif(poppy, new ConsLoMotif(daisy, new MtLoMotif())));

	IMotif flowers = new GroupMotif("flowers", flowerGroup);
	IMotif tree = new ChainStitchMotif("tree", 3.0);
	IMotif bird = new CrossStitchMotif("bird", 4.5);
	ILoMotif natureGroup = new ConsLoMotif(bird, new ConsLoMotif(tree, new ConsLoMotif(flowers, new MtLoMotif())));
	IMotif nature = new GroupMotif("nature", natureGroup);

	EmbroideryPiece pillowcover = new EmbroideryPiece("Pillow Cover", nature);

	boolean testAverageDifficulty(Tester t) {
		return t.checkInexact(pillowcover.averageDifficulty(), 3.93, 0.01)
				&& t.checkInexact(flowers.averageDifficulty(), 4.3, 0.1);
	}

	boolean testEmbroideryInfo(Tester t) {
		return t.checkExpect(pillowcover.embroideryInfo(),
				"Pillow Cover: bird (cross stitch), tree (chain stitch), rose (cross stitch), poppy (chain stitch), daisy (cross stitch).");
	}
}