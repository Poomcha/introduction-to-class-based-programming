import tester.*;

interface IItem {
	// compute the unit price (cents/grams) of a product
	double unitPrice();

	// determine if the unit price of a grocery is lower than some given amount
	boolean lowerUnitPrice(double price);

	// which determines whether a grocery item’s unit price is less than some other
	// (presumably) comparable item’s unit price
	boolean cheaperThan(IItem grocery);
}

abstract class AItem implements IItem {
	String brand;
	int weight; // grams
	double price; // cents

	AItem(String brand, int weight, double price) {
		this.brand = brand;
		this.weight = weight;
		this.price = price;
	}

	public double unitPrice() {
		return this.price / this.weight;
	}

	public boolean lowerUnitPrice(double price) {
		return this.unitPrice() < price;
	}

	public boolean cheaperThan(IItem grocery) {
		return this.lowerUnitPrice(grocery.unitPrice());
	}
}

abstract class AItemFlavor extends AItem {
	String flavor;

	AItemFlavor(String brand, int weight, double price, String flavor) {
		super(brand, weight, price);

		this.flavor = flavor;
	}
}

class Coffee extends AItem {
	ICoffeeType type;

	Coffee(String brand, int weight, double price, ICoffeeType type) {
		super(brand, weight, price);

		this.type = type;
	}
}

interface ICoffeeType {

}

class Regular implements ICoffeeType {
	Regular() {

	}
}

class Decaffeinated implements ICoffeeType {
	Decaffeinated() {

	}
}

class Juice extends AItemFlavor {
	IPackaging packaging;

	Juice(String brand, int weight, double price, String flavor, IPackaging packaging) {
		super(brand, weight, price, flavor);

		this.packaging = packaging;
	}
}

interface IPackaging {

}

class Frozen implements IPackaging {
	Frozen() {

	}
}

class Fresh implements IPackaging {
	Fresh() {

	}
}

class Bottled implements IPackaging {
	Bottled() {

	}
}

class Canned implements IPackaging {
	Canned() {

	}
}

class IceCream extends AItemFlavor {
	IceCream(String brand, int weight, double price, String flavor) {
		super(brand, weight, price, flavor);
	}

}