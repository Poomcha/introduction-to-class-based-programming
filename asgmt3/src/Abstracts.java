class Train {
	Schedule s;
	Route r;
	
	Train(Schedule s, Route r) {
		this.s = s;
		this.r = r;
	}
}

class ExpressTrain extends Train {
	Stop st;
	String name;
	
	ExpressTrain(Schedule s, Route r, Stop st, String name) {
		super(s, r);
		
		this.st = st;
		this.name = name;
	}
}

class Schedule {
	
}
class Route {
	
}
class Stop {
	
}