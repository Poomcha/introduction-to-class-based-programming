package asgmt7;

import java.util.function.BiFunction;
import java.util.function.Function;

import tester.*;

interface IArith {
	<R> R accept(IArithVisitor<R> visitor);
}

class Const implements IArith {
	double num;

	Const(double num) {
		this.num = num;
	}

	public <R> R accept(IArithVisitor<R> visitor) {
		return visitor.visitConst(this);
	}
}

class UnaryFormula implements IArith {
	Function<Double, Double> func;
	String name;
	IArith child;

	UnaryFormula(Function<Double, Double> func, String name, IArith child) {
		this.func = func;
		this.name = name;
		this.child = child;
	}

	public <R> R accept(IArithVisitor<R> visitor) {
		return visitor.visitUnaryFormula(this);
	}
}

class BinaryFormula implements IArith {
	BiFunction<Double, Double, Double> func;
	String name;
	IArith left;
	IArith right;

	BinaryFormula(BiFunction<Double, Double, Double> func, String name, IArith left, IArith right) {
		this.func = func;
		this.name = name;
		this.left = left;
		this.right = right;
	}

	public <R> R accept(IArithVisitor<R> visitor) {
		return visitor.visitBinaryFormula(this);
	}
}

class Neg implements Function<Double, Double> {
	public Double apply(Double x) {
		return -x;
	}
}

class Sqr implements Function<Double, Double> {
	public Double apply(Double x) {
		return Math.sqrt(x);
	}
}

class Plus implements BiFunction<Double, Double, Double> {
	public Double apply(Double x, Double y) {
		return x + y;
	}
}

class Minus implements BiFunction<Double, Double, Double> {
	public Double apply(Double x, Double y) {
		return x - y;
	}
}

class Mul implements BiFunction<Double, Double, Double> {
	public Double apply(Double x, Double y) {
		return x * y;
	}
}

class Div implements BiFunction<Double, Double, Double> {
	public Double apply(Double x, Double y) {
		return x / y;
	}
}

interface IArithVisitor<R> extends Function<IArith, R> {
	R visitConst(Const c);

	R visitUnaryFormula(UnaryFormula uf);

	R visitBinaryFormula(BinaryFormula bf);
}

abstract class AArithVisitor<R> implements IArithVisitor<R> {
	abstract public R visitConst(Const c);

	abstract public R visitUnaryFormula(UnaryFormula uf);

	abstract public R visitBinaryFormula(BinaryFormula bf);

	public R apply(IArith tree) {
		return tree.accept(this);
	}
}

class EvalVisitor extends AArithVisitor<Double> {
	public Double visitConst(Const c) {
		return c.num;
	}

	public Double visitUnaryFormula(UnaryFormula uf) {
		return uf.func.apply(this.apply(uf.child));
	}

	public Double visitBinaryFormula(BinaryFormula bf) {
		return bf.func.apply(this.apply(bf.left), this.apply(bf.right));
	}

}

class PrintVisitor extends AArithVisitor<String> {
	public String visitConst(Const c) {
		return Double.toString(c.num);
	}

	public String visitUnaryFormula(UnaryFormula uf) {
		return String.format("(%s %s)", uf.name, this.apply(uf.child));
	}

	public String visitBinaryFormula(BinaryFormula bf) {
		return String.format("(%s %s %s)", bf.name, this.apply(bf.left), this.apply(bf.right));
	}
}

class DoublerVisitor extends AArithVisitor<IArith> {
	public IArith visitConst(Const c) {
		return new Const(2 * c.num);
	}

	public IArith visitUnaryFormula(UnaryFormula uf) {
		return new UnaryFormula(uf.func, uf.name, this.apply(uf.child));
	}

	public IArith visitBinaryFormula(BinaryFormula bf) {
		return new BinaryFormula(bf.func, bf.name, this.apply(bf.left), this.apply(bf.right));
	}
}

class NoNegativeResultsVisitor extends AArithVisitor<Boolean> {
	public Boolean visitConst(Const c) {
		return c.num > 0;
	}

	public Boolean visitUnaryFormula(UnaryFormula uf) {
		return !uf.name.equals("neg") && this.apply(uf.child);
	}

	public Boolean visitBinaryFormula(BinaryFormula bf) {
		return this.apply(bf.left) && this.apply(bf.right) && bf.accept(new EvalVisitor()) > 0;
	}
}

class ExamplesVisitors {
	IArith one = new Const(1.0);
	IArith two = new Const(2.0);
	IArith three = new Const(3.0);
	IArith none = new UnaryFormula(new Neg(), "neg", this.one);
	IArith reone = new UnaryFormula(new Neg(), "neg", this.none);
	IArith plus23 = new BinaryFormula(new Plus(), "plus", this.two, this.three);
	IArith minus31 = new BinaryFormula(new Minus(), "minus", this.three, this.one);
	IArith minus13 = new BinaryFormula(new Minus(), "minus", this.one, this.three);
	IArith neg3 = new UnaryFormula(new Neg(), "neg", this.three);
	IArith minusneg31 = new BinaryFormula(new Minus(), "minus", this.neg3, this.one);
	IArith mulplus23minus32 = new BinaryFormula(new Mul(), "mul", this.plus23, this.minus31);
	IArith mulplus23minus13 = new BinaryFormula(new Mul(), "mul", this.plus23, this.minus13);
	IArith mulplus23minusneg31 = new BinaryFormula(new Mul(), "mul", this.plus23, this.minusneg31);

	boolean testEvalVisitor(Tester t) {
		return t.checkInexact(this.none.accept(new EvalVisitor()), -1.0, 0.1)
				&& t.checkInexact(this.reone.accept(new EvalVisitor()), 1.0, 0.1)
				&& t.checkInexact(this.mulplus23minus32.accept(new EvalVisitor()), 10.0, 0.1);
	}

	boolean testPrintVisitor(Tester t) {
		return t.checkExpect(this.one.accept(new PrintVisitor()), "1.0")
				&& t.checkExpect(this.none.accept(new PrintVisitor()), "(neg 1.0)")
				&& t.checkExpect(this.plus23.accept(new PrintVisitor()), "(plus 2.0 3.0)") && t.checkExpect(
						this.mulplus23minus32.accept(new PrintVisitor()), "(mul (plus 2.0 3.0) (minus 3.0 1.0))");
	}

	boolean testDoublerVisitor(Tester t) {
		return t.checkExpect(this.one.accept(new DoublerVisitor()), this.two)
				&& t.checkExpect(this.none.accept(new DoublerVisitor()), new UnaryFormula(new Neg(), "neg", this.two));
	}

	boolean testNoNegativeResultsVisitor(Tester t) {
		return t.checkExpect(this.one.accept(new NoNegativeResultsVisitor()), true)
				&& t.checkExpect(this.none.accept(new NoNegativeResultsVisitor()), false)
				&& t.checkExpect(this.minus31.accept(new NoNegativeResultsVisitor()), true)
				&& t.checkExpect(this.mulplus23minus13.accept(new NoNegativeResultsVisitor()), false)
				&& t.checkExpect(this.mulplus23minusneg31.accept(new NoNegativeResultsVisitor()), false);
	}
}