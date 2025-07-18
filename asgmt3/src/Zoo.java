interface IZooAnimal {

}

abstract class AZooAnimal {
	String name;
	int weight;

	AZooAnimal(String name, int weight) {
		this.name = name;
		this.weight = weight;
	}
}

class Lion extends AZooAnimal {
	int meat;

	Lion(String name, int weight, int meat) {
		super(name, weight);

		this.meat = meat;
	}
}

class Snake extends AZooAnimal {
	int length;

	Snake(String name, int weight, int length) {
		super(name, weight);

		this.length = length;
	}
}

class Monkey extends AZooAnimal {
	String food;

	Monkey(String name, int weight, String food) {
		super(name, weight);

		this.food = food;
	}
}

interface ISalesItem {
}

abstract class ASalesItem implements ISalesItem {
	int originalPrice;
	
	ASalesItem(int originalPrice) {
		this.originalPrice = originalPrice;
	}
}

class DeepDiscount extends ASalesItem {
	int originalPrice;

	DeepDiscount(int originalPrice) {
		super(originalPrice);
	}
}

class RegularDiscount extends ASalesItem {
	int discountPercentage;

	RegularDiscount(int originalPrice, int discountPercentage) {
		super(originalPrice);
		
		this.discountPercentage = discountPercentage;
	}
}
