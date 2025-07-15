interface IHousing {

}

abstract class AHousing implements IHousing {
	int population;

	AHousing(int population) {
		this.population = population;
	}
}

class Hut extends AHousing {
	int capacity;

	Hut(int population, int capacity) {
		super(population);

		this.capacity = capacity;
	}
}

class Inn extends AHousing {
	String name;
	int capacity;
	int stalls;

	Inn(int population, String name, int capacity, int stalls) {
		super(population);

		this.name = name;
		this.capacity = capacity;
		this.stalls = stalls;
	}
}

class Castle extends AHousing {
	String name;
	String owners;
	int carriages;

	Castle(int population, String name, String owners, int carriages) {
		super(population);

		this.name = name;
		this.owners = owners;
		this.carriages = carriages;
	}
}

interface ITransportation {

}

abstract class ATransportation implements ITransportation {
	IHousing from;
	IHousing to;

	ATransportation(IHousing from, IHousing to) {
		this.from = from;
		this.to = to;
	}
}

class Horse extends ATransportation {
	String name;
	String color;

	Horse(IHousing from, IHousing to, String name, String color) {
		super(from, to);

		this.name = name;
		this.color = color;
	}
}

class Carriage extends ATransportation {
	int tonnage;

	Carriage(IHousing from, IHousing to, int tonnage) {
		super(from, to);

		this.tonnage = tonnage;
	}
}

class ExamplesTraveling {
	IHousing hovel = new Hut(1, 5);
	IHousing winterfell = new Castle(500, "Winterfell", "Stark", 6);
	IHousing crossroads = new Inn(20, "Inn At The Crossroads", 40, 12);
	
	ITransportation horse1 = new Horse(hovel, crossroads, "Zouil", "Grey");
	ITransportation horse2 = new Horse(crossroads, hovel, "Hetres", "Auburn");
	ITransportation carriage1 = new Carriage(crossroads, winterfell, 3);
	ITransportation carriage2 = new Carriage(winterfell, crossroads, 8);
}
