import tester.*;

class Image {
	int width; // in pixels
	int height; // in pixels
	String source;

	Image(int width, int height, String source) {
		this.width = width;
		this.height = height;
		this.source = source;
	}

	public String sizeString() {
		return this.sizeStringHelper(this.area());
	}

	public String sizeStringHelper(int area) {
		if (area <= 10_000) {
			return "small";
		} else if (area <= 1_000_000) {
			return "medium";
		} else {
			return "large";
		}
	}

	public int area() {
		return this.width * this.height;
	}
}

class ExamplesImages {
	Image small = new Image(40, 40, "favicon");
	Image medium = new Image(400, 400, "profile");
	Image large = new Image(4080, 2560, "landscape");

	boolean testSizeString(Tester t) {
		return t.checkExpect(small.sizeString(), "small") && t.checkExpect(medium.sizeString(), "medium")
				&& t.checkExpect(large.sizeString(), "large");
	}
}
