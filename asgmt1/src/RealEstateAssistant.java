

class House {
	String kind;
	int rooms;
	Address address;
	int price;

	House(String kind, int rooms, Address address, int price) {
		this.kind = kind;
		this.rooms = rooms;
		this.address = address;
		this.price = price;
	}
}

class Address {
	int number;
	String street;
	String city;

	Address(int number, String street, String city) {
		this.number = number;
		this.street = street;
		this.city = city;
	}
}

interface ILoHouses {

}

class MtLoHouses implements ILoHouses {
	MtLoHouses() {

	}
}

class ConsLoHouses implements ILoHouses {
	House first;
	ILoHouses rest;

	ConsLoHouses(House first, ILoHouses rest) {
		this.first = first;
		this.rest = rest;
	}
}

class ExamplesHouses {
	House ranch = new House("Ranch", 7, new Address(23, "Maple Street", "Brooklyn"), 375000);
	House colonial = new House("Colonial", 9, new Address(5, "Joye Road", "Newton"), 450000);
	House cape = new House("Cape", 6, new Address(83, "Winslow Road", "Waltham"), 235000);

	ILoHouses mtLoHouses = new MtLoHouses();
	ILoHouses r = new ConsLoHouses(ranch, mtLoHouses);
	ILoHouses rcc = new ConsLoHouses(ranch, new ConsLoHouses(colonial, new ConsLoHouses(cape, mtLoHouses)));
}
