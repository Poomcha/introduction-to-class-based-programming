import tester.*;

interface ILog {
	// to compute the total numbers of miles recorded in this log
	double miles();

	// to compute the total miles of a specific month
	ILog oneMonth(int month, int year);

	// to compute the total distance ran in a given month
	double oneMonthDistance(int month, int year);

	// to compute the longest run, eventually in a time period
	double longestRunWithin(Date start, Date end);

	// longestRunWithin helper
	double longestRunWithinHelper(Date start, Date end, double longest);
	
	// to compute if all distances, eventually in a time period are smaller than a distance
	boolean isAllSmallerThan(Date start, Date end, double distance);
}

class MtLog implements ILog {
	MtLog() {

	}

	public double miles() {
		return 0;
	}

	public ILog oneMonth(int month, int year) {
		return new MtLog();
	}

	public double oneMonthDistance(int month, int year) {
		return 0;
	}

	public double longestRunWithin(Date start, Date end) {
		return this.longestRunWithinHelper(start, end, 0);
	}

	public double longestRunWithinHelper(Date start, Date end, double longest) {
		return longest;
	}
	
	public boolean isAllSmallerThan(Date start, Date end, double distance) {
		return true;
	}
}

class ConsLog implements ILog {
	Entry first;
	ILog rest;

	ConsLog(Entry first, ILog rest) {
		this.first = first;
		this.rest = rest;
	}

	public double miles() {
		return this.first.distance + this.rest.miles();
	}

	public ILog oneMonth(int month, int year) {
		if (this.first.sameMonthAndYear(month, year)) {
			return new ConsLog(this.first, this.rest.oneMonth(month, year));
		} else {
			return this.rest.oneMonth(month, year);
		}
	}

	public double oneMonthDistance(int month, int year) {
		return this.oneMonth(month, year).miles();
	}

	public double longestRunWithin(Date start, Date end) {
		return this.longestRunWithinHelper(start, end, 0);
	}

	public double longestRunWithinHelper(Date start, Date end, double longest) {
		if (this.first.d.in(start, end)) {
			if (this.first.distance > longest) {
				return this.rest.longestRunWithinHelper(start, end, this.first.distance);
			} else {
				return this.rest.longestRunWithinHelper(start, end, longest);
			}
		} else {
			return this.rest.longestRunWithinHelper(start, end, longest);
		}
	}
	
	public boolean isAllSmallerThan(Date start, Date end, double distance) {
		if (this.longestRunWithin(start, end) < distance) {
			return true;
		} else {
			return false;
		}
	}
}

class Entry {
	Date d;
	double distance;
	int duration;
	String comment;

	Entry(Date d, double distance, int duration, String comment) {
		this.d = d;
		this.distance = distance;
		this.duration = duration;
		this.comment = comment;
	}

	public boolean sameMonthAndYear(int month, int year) {
		return this.d.sameMonthAndYear(month, year);
	}
}

class Date {
	int day;
	int month;
	int year;

	Date(int day, int month, int year) {
		this.day = day;
		this.month = month;
		this.year = year;
	}

	public boolean sameMonthAndYear(int month, int year) {
		return this.month == month && this.year == year;
	}

	public boolean in(Date start, Date end) {
		return (this.post(start) && this.ante(end)) || (start == null && end == null);
	}

	public boolean post(Date d) {
		return this.year >= d.year && this.month >= d.month && this.day > d.day;
	}

	public boolean ante(Date d) {
		return this.year <= d.year && this.month <= d.month && this.day < d.day;
	}
}