

class Automobile {
	String model;
	int price;
	double mileage;
	boolean used;

	Automobile(String model, int price, double mileage, boolean used) {
		this.model = model;
		this.price = price;
		this.mileage = mileage;
		this.used = used;
	}
}

class ExamplesAutomobiles {
	Automobile ford = new Automobile("Ford", 15000, 12, false);
	Automobile renault = new Automobile("Renault", 5000, 6, true);
	Automobile ferrari = new Automobile("Ferrari", 120000, 22, true);
}
