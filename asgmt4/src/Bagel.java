import tester.*;

class BagelRecipe {
	double flour;
	double water;
	double yeast;
	double salt;
	double malt;

	BagelRecipe(double flour, double water, double yeast, double salt, double malt) {
		if (flour * 1 / 20 - yeast <= 0) {
			throw new IllegalArgumentException("Not enough yeast.");
		}
		if (flour != water) {
			throw new IllegalArgumentException("Flour's weight should equal water's weight.");
		}
		if (yeast != malt) {
			throw new IllegalArgumentException("Yeast's weight should be equal to malt's weight.");
		}
		if (yeast + salt != flour / 20) {
			throw new IllegalArgumentException(
					"Yeast's weight + salts's weight should be equal to 1/20th malt's weight.");
		}

		this.flour = flour;
		this.water = water;
		this.yeast = yeast;
		this.salt = salt;
		this.malt = malt;
	}

	BagelRecipe(double flour, double yeast) {
		new BagelRecipe(flour, flour, yeast, flour * 1 / 20 - yeast, yeast);
	}

	BagelRecipe(double flour, double yeast, double salt) {
		new BagelRecipe(flour, (4 + 1 / 4) * flour / 8, yeast, salt / 48, (5 / 11) * yeast / 48);
	}

	public boolean sameRecipe(BagelRecipe other) {
		return Math.abs(other.flour - this.flour) <= 0.001 && Math.abs(other.water - this.water) <= 0.001
				&& Math.abs(other.yeast - this.yeast) <= 0.001 && Math.abs(other.salt - this.salt) <= 0.001
				&& Math.abs(other.malt - this.malt) <= 0.001;
	}
}

class ExamplesBagel {
	BagelRecipe b1 = new BagelRecipe(10.0, 10.0, 0.25, 0.25, 0.25);
	BagelRecipe b2 = new BagelRecipe(10.0, 10.0, 0.25, 0.25, 0.25);
	BagelRecipe b3 = new BagelRecipe(10.0, 0.41);

	boolean testBagelRecipe(Tester t) {
		return t.checkConstructorException(new IllegalArgumentException("Not enough yeast."), "BagelRecipe", 10.0, 10.0,
				2.0, 0.25, 2.0)
				&& t.checkConstructorException(
						new IllegalArgumentException("Flour's weight should equal water's weight."), "BagelRecipe",
						10.0, 7.0, 0.3, 7.0, 8.0)
				&& t.checkConstructorException(
						new IllegalArgumentException("Yeast's weight should be equal to malt's weight."), "BagelRecipe",
						10.0, 10.0, 0.3, 9.0, 0.5)
				&& t.checkConstructorException(
						new IllegalArgumentException(
								"Yeast's weight + salts's weight should be equal to 1/20th malt's weight."),
						"BagelRecipe", 10.0, 10.0, 0.4, 9.0, 0.4)
				&& t.checkConstructorNoException("1rst Constructor", "BagelRecipe", 10.0, 10.0, 0.25, 0.25, 0.25)
				&& t.checkConstructorNoException("2nd Constructor", "BagelRecipe", 10.0, 0.25);
	}

	boolean testSameRecipe(Tester t) {
		return t.checkExpect(b1.sameRecipe(b2), true) && t.checkExpect(b2.sameRecipe(b3), false);
	}
}
