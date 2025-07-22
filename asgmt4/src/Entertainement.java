import tester.*;

interface IEntertainment {
	// compute the total price of this Entertainment
	double totalPrice();

	// computes the minutes of entertainment of this IEntertainment
	int duration();

	// produce a String that shows the name and price of this IEntertainment
	String format();

	// is this IEntertainment the same as that one?
	boolean sameEntertainment(IEntertainment that);

	boolean sameMagazine(Magazine that);

	boolean sameTVSeries(TVSeries that);

	boolean samePodcast(Podcast that);

}

abstract class AEntertainment implements IEntertainment {
	String name;
	double price;
	int installments;

	AEntertainment(String name, double price, int installments) {
		this.name = name;
		this.price = price;
		this.installments = installments;
	}

	public double totalPrice() {
		return this.price * this.installments;
	}

	public int duration() {
		return this.installments * 50;
	}

	public String format() {
		return String.format("%s, %.2f.", this.name, this.price);
	}

	public abstract boolean sameEntertainment(IEntertainment other);

	public boolean sameMagazine(Magazine other) {
		return false;
	}

	public boolean sameTVSeries(TVSeries other) {
		return false;
	}

	public boolean samePodcast(Podcast other) {
		return false;
	}

	public boolean sameAEntertainment(AEntertainment other) {
		return this.name.equals(other.name) && this.price == other.price && this.installments == other.installments;
	}
}

class Magazine extends AEntertainment {
	String genre;
	int pages;

	Magazine(String name, double price, String genre, int pages, int installments) {
		super(name, price, installments);

		this.genre = genre;
		this.pages = pages;
	}

	// computes the minutes of entertainment of this Magazine, (includes all
	// installments)
	@Override
	public int duration() {
		return this.installments * this.pages * 5;
	}

	// is this Magazine the same as that IEntertainment?
	public boolean sameEntertainment(IEntertainment that) {
		return that.sameMagazine(this);
	}

	@Override
	public boolean sameMagazine(Magazine that) {
		return this.sameAEntertainment(that) && this.genre.equals(that.genre) && this.pages == that.pages;
	}
}

class TVSeries extends AEntertainment {
	String corporation;

	TVSeries(String name, double price, int installments, String corporation) {
		super(name, price, installments);

		this.corporation = corporation;
	}

	// is this TVSeries the same as that IEntertainment?
	public boolean sameEntertainment(IEntertainment that) {
		return that.sameTVSeries(this);
	}

	@Override
	public boolean sameTVSeries(TVSeries that) {
		return this.sameAEntertainment(that) && this.corporation.equals(that.corporation);
	}
}

class Podcast extends AEntertainment {

	Podcast(String name, double price, int installments) {
		super(name, price, installments);
	}

	// is this Podcast the same as that IEntertainment?
	public boolean sameEntertainment(IEntertainment that) {
		return that.samePodcast(this);
	}

	@Override
	public boolean samePodcast(Podcast that) {
		return this.sameAEntertainment(that);
	}

}

class ExamplesEntertainment {
	IEntertainment rollingStone = new Magazine("Rolling Stone", 2.55, "Music", 60, 12);
	IEntertainment rollingSto = new Magazine("Rolling Sto", 2.55, "Music", 60, 12);
	IEntertainment houseOfCards = new TVSeries("House of Cards", 5.25, 13, "Netflix");
	IEntertainment serial = new Podcast("Serial", 0.0, 8);

	// testing total price method
	boolean testTotalPrice(Tester t) {
		return t.checkInexact(this.rollingStone.totalPrice(), 2.55 * 12, .0001)
				&& t.checkInexact(this.houseOfCards.totalPrice(), 5.25 * 13, .0001)
				&& t.checkInexact(this.serial.totalPrice(), 0.0, .0001);
	}

	boolean testDuration(Tester t) {
		return t.checkExpect(this.rollingStone.duration(), 60 * 12 * 5)
				&& t.checkExpect(this.houseOfCards.duration(), 13 * 50)
				&& t.checkExpect(this.serial.duration(), 8 * 50);
	}

	boolean testFormat(Tester t) {
		return t.checkExpect(this.rollingStone.format(), "Rolling Stone, 2,55.")
				&& t.checkExpect(this.houseOfCards.format(), "House of Cards, 5,25.")
				&& t.checkExpect(this.serial.format(), "Serial, 0,00.");
	}

	boolean testSameEntertainment(Tester t) {
		return t.checkExpect(this.rollingStone.sameEntertainment(this.rollingStone), true)
				&& t.checkExpect(this.houseOfCards.sameEntertainment(this.houseOfCards), true)
				&& t.checkExpect(this.serial.sameEntertainment(this.serial), true)
				&& t.checkExpect(this.rollingStone.sameEntertainment(this.houseOfCards), false)
				&& t.checkExpect(this.houseOfCards.sameEntertainment(this.rollingStone), false)
				&& t.checkExpect(this.rollingSto.sameEntertainment(this.rollingStone), false);
	}
}