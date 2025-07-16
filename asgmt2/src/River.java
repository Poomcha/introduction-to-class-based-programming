import tester.*;

class Mouth {
	Location loc;
	IRiver river;

	Mouth(Location loc, IRiver river) {
		this.loc = loc;
		this.river = river;
	}

	public int sources() {
		return this.river.sources();
	}

	public boolean onRiver(Location aloc) {
		return this.river.onRiver(aloc);
	}

	public int length() {
		return this.river.length();
	}

	public int maxLength() {
		return this.river.maxLength(0);
	}

	public int confluences() {
		return this.river.confluences();
	}

	public ILoLocation locations() {
		return new ConsLoLocation(this.loc, this.river.locations());
	}
}

interface IRiver {
	// compute the number of sources feeding this river
	int sources();

	// compute if a location is on the river
	boolean onRiver(Location aloc);

	// compute the total length of the river
	int length();

	// compute the length of longest path through the river system
	int maxLength(int longest);

	// compute the number of confluences
	int confluences();

	// compute a list of all locations on the river
	ILoLocation locations();
}

abstract class ARiver implements IRiver {
	int miles;
	Location loc;

	ARiver(int miles, Location loc) {
		this.miles = miles;
		this.loc = loc;
	}
}

class Source extends ARiver {

	Source(int miles, Location loc) {
		super(miles, loc);
	}

	public int sources() {
		return 1;
	}

	public boolean onRiver(Location aloc) {
		return this.loc.sameLocation(aloc);
	}

	public int length() {
		return this.miles;
	}

	@Override
	public int maxLength(int longest) {
		if (this.length() > longest) {
			return this.length();
		} else {
			return longest;
		}
	}

	@Override
	public int confluences() {
		return 0;
	}

	@Override
	public ILoLocation locations() {
		return new ConsLoLocation(this.loc, new MtLoLocation());
	}
}

class Confluence extends ARiver {
	int miles;
	Location loc;
	IRiver left;
	IRiver right;

	Confluence(int miles, Location loc, IRiver left, IRiver right) {
		super(miles, loc);
		this.left = left;
		this.right = right;
	}

	public int sources() {
		return this.left.sources() + this.right.sources();
	}

	public boolean onRiver(Location aloc) {
		return this.loc.sameLocation(aloc) || this.left.onRiver(aloc) || this.right.onRiver(aloc);
	}

	public int length() {
		return this.miles + this.left.length() + this.right.length();
	}

	@Override
	public int maxLength(int longest) {
		if (this.length() > longest) {
			return this.maxLengthHelper(this.left, this.right, this.length());
		} else {
			return this.maxLengthHelper(this.left, this.right, longest);
		}
	}

	public int maxLengthHelper(IRiver left, IRiver right, int longest) {
		return Math.max(Math.max(left.maxLength(longest), right.maxLength(longest)), longest);
	}

	@Override
	public int confluences() {
		return 1 + this.left.confluences() + this.right.confluences();
	}

	@Override
	public ILoLocation locations() {
		return new ConsLoLocation(this.loc, this.left.locations().appendLocations(this.right.locations()));
	}
}

class Location {
	int x;
	int y;
	String name;

	Location(int x, int y, String name) {
		this.x = x;
		this.y = y;
		this.name = name;
	}

	public boolean sameLocation(Location aloc) {
		return this.x == aloc.x || this.y == aloc.y;
	}
}

interface ILoLocation {
	ILoLocation appendLocations(ILoLocation list);
}

class MtLoLocation implements ILoLocation {
	MtLoLocation() {
		
	}
	
	public ILoLocation appendLocations(ILoLocation list) {
		return list;
	}
}

class ConsLoLocation implements ILoLocation {
	Location first;
	ILoLocation rest;

	ConsLoLocation(Location first, ILoLocation rest) {
		this.first = first;
		this.rest = rest;
	}
	
	public ILoLocation appendLocations(ILoLocation list) {
		return new ConsLoLocation(this.first, this.rest.appendLocations(list));
	}
}
