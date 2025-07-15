import tester.*;

class WeatherRecord {
	Date d;
	TemperatureRange today;
	TemperatureRange normal;
	TemperatureRange record;
	int precipitation;

	WeatherRecord(Date d, TemperatureRange today, TemperatureRange normal, TemperatureRange record, int precipitation) {
		this.d = d;
		this.today = today;
		this.normal = normal;
		this.record = record;
		this.precipitation = precipitation;
	}

	boolean withinRange() {
		return this.today.withinRange(this.normal);
	}

	boolean rainyDay(int reference) {
		return this.precipitation > reference;
	}

	boolean recordDay() {
		return this.today.recordDay(this.record);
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
}

class TemperatureRange {
	int high;
	int low;

	TemperatureRange(int high, int low) {
		this.high = high;
		this.low = low;
	}

	int getHigh() {
		return this.high;
	}

	int getLow() {
		return this.low;
	}

	boolean withinRange(TemperatureRange reference) {
		return this.high <= reference.getHigh() && this.low >= reference.getLow();
	}

	boolean recordDay(TemperatureRange reference) {
		return this.high > reference.getHigh() || this.low < reference.getLow();
	}
}