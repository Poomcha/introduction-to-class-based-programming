package asgmt6;

import java.util.Comparator;

import tester.*;

class Book {
	String title;
	String author;
	int price;

	Book(String title, String author, int price) {
		this.title = title;
		this.author = author;
		this.price = price;
	}

	public boolean sameBook(Book other) {
		return this.title.equals(other.title) && this.author.equals(other.author) && this.price == other.price;
	}
}

class BookByTitle implements Comparator<Book> {
	public int compare(Book b1, Book b2) {
		return b1.title.compareTo(b2.title);
	}
}

class BookByAuthor implements Comparator<Book> {
	public int compare(Book b1, Book b2) {
		return b1.author.compareTo(b2.author);
	}
}

class BookByPrice implements Comparator<Book> {
	public int compare(Book b1, Book b2) {
		return b1.price - b2.price;
	}
}

abstract class ABST<T> {
	Comparator<T> order;

	ABST(Comparator<T> order) {
		this.order = order;
	}

	abstract ABST<T> insert(T t);

	abstract boolean present(T t);

	abstract T getLeftMost();

	boolean isLeaf() {
		return true;
	}

	abstract ABST<T> getRight();

	abstract boolean sameTree(ABST<T> other);

	abstract boolean sameTreeHelper(Node<T> other);

	abstract boolean sameData(ABST<T> other);

	abstract boolean sameDataHelper(ABST<T> other);

	abstract IList<T> buildList();

	abstract IList<T> buildListHelper(IList<T> acc);
}

class Leaf<T> extends ABST<T> {
	Leaf(Comparator<T> order) {
		super(order);
	}

	ABST<T> insert(T t) {
		return new Node<T>(this.order, t, this, this);
	}

	boolean present(T t) {
		return false;
	}

	T getLeftMost() {
		throw new RuntimeException("No leftmost item of an empty tree");
	}

	ABST<T> getRight() {
		throw new RuntimeException("No right of an empty tree");
	}

	boolean sameTree(ABST<T> other) {
		return other.isLeaf();
	}

	boolean sameTreeHelper(Node<T> other) {
		return false;
	}

	boolean sameData(ABST<T> other) {
		return other.isLeaf();
	}

	boolean sameDataHelper(ABST<T> other) {
		return false;
	}

	IList<T> buildList() {
		return new MtList<T>();
	}

	IList<T> buildListHelper(IList<T> acc) {
		return acc;
	}
}

class Node<T> extends ABST<T> {
	T data;
	ABST<T> right;
	ABST<T> left;

	Node(Comparator<T> order, T data, ABST<T> left, ABST<T> right) {
		super(order);

		this.data = data;
		this.left = left;
		this.right = right;
	}

	ABST<T> insert(T t) {
		if (this.order.compare(t, this.data) < 0) {
			return new Node<T>(this.order, this.data, this.left.insert(t), this.right);
		} else {
			return new Node<T>(this.order, this.data, this.left, this.right.insert(t));
		}
	}

	boolean present(T t) {
		if (this.order.compare(this.data, t) == 0) {
			return true;
		} else {
			return this.left.present(t) || this.right.present(t);
		}
	}

	T getLeftMost() {
		if (this.left.isLeaf()) {
			return this.data;
		} else {
			return this.left.getLeftMost();
		}
	}

	@Override
	boolean isLeaf() {
		return false;
	}

	ABST<T> getRight() {
		if (this.left.isLeaf()) {
			return this.right;
		} else {
			return new Node<T>(this.order, this.data, this.left.getRight(), this.right);
		}
	}

	boolean sameTree(ABST<T> other) {
		return other.sameTreeHelper(this);
	}

	boolean sameTreeHelper(Node<T> other) {
		if (this.order.compare(this.data, other.data) == 0) {
			return true && this.left.sameTree(other.left) && this.right.sameTree(other.right);
		} else {
			return false;
		}
	}

	boolean sameData(ABST<T> other) {
		return other.sameDataHelper(this);
	}

	boolean sameDataHelper(ABST<T> other) {
		return other.present(this.getLeftMost()) && other.getRight().sameData(this.getRight());
	}

	IList<T> buildList() {
		return this.left.buildListHelper(new ConsLo<T>(this.data, this.right.buildList()));
	}

	IList<T> buildListHelper(IList<T> acc) {
		return this.left.buildListHelper(new ConsLo<T>(this.data, this.right.buildListHelper(acc)));
	}
}

class ExamplesABST {
	Book b1 = new Book("b1", "A", 40);
	Book b2 = new Book("b2", "T", 25);
	Book b3 = new Book("b3", "E", 35);
	Book b4 = new Book("b4", "J", 10);
	Book b5 = new Book("b5", "Z", 15);

	BookByTitle byTitle = new BookByTitle();

	ABST<Book> leafByTitle = new Leaf<Book>(new BookByTitle());

	ABST<Book> b1ByTitle = new Node<Book>(byTitle, b1, leafByTitle, leafByTitle);
	ABST<Book> b2ByTitle = new Node<Book>(byTitle, b2, leafByTitle, leafByTitle);
	ABST<Book> b3ByTitle = new Node<Book>(byTitle, b3, leafByTitle, leafByTitle);
	ABST<Book> b4ByTitle = new Node<Book>(byTitle, b4, leafByTitle, leafByTitle);
	ABST<Book> b5ByTitle = new Node<Book>(byTitle, b5, leafByTitle, leafByTitle);

	ABST<Book> b1_B4ByTitle = new Node<Book>(byTitle, b1, leafByTitle, b4ByTitle);
	ABST<Book> b1_B4B2ByTitle = new Node<Book>(byTitle, b1, leafByTitle,
			new Node<Book>(byTitle, b4, b2ByTitle, leafByTitle));
	ABST<Book> b1_B4_B5ByTitle = new Node<Book>(byTitle, b1, leafByTitle,
			new Node<Book>(byTitle, b4, leafByTitle, b5ByTitle));

	ABST<Book> fullB1ByTitle = new Node<Book>(byTitle, b1, leafByTitle,
			new Node<Book>(byTitle, b2, leafByTitle, new Node<Book>(byTitle, b3, leafByTitle,
					new Node<Book>(byTitle, b4, leafByTitle, new Node<Book>(byTitle, b5, leafByTitle, leafByTitle)))));

	ABST<Book> fullB3ByTitle = new Node<Book>(byTitle, b3,
			new Node<Book>(byTitle, b2, new Node<Book>(byTitle, b1, leafByTitle, leafByTitle), leafByTitle),
			new Node<Book>(byTitle, b4, leafByTitle, new Node<Book>(byTitle, b5, leafByTitle, leafByTitle)));

	ABST<Book> fullB3ByTitleRemoveLeftMost = new Node<Book>(byTitle, b3,
			new Node<Book>(byTitle, b2, leafByTitle, leafByTitle),
			new Node<Book>(byTitle, b4, leafByTitle, new Node<Book>(byTitle, b5, leafByTitle, leafByTitle)));

	ABST<Book> fullB3ByTitleForGetLeft = new Node<Book>(byTitle, b3,
			new Node<Book>(byTitle, b1, leafByTitle, b2ByTitle), new Node<Book>(byTitle, b4, leafByTitle, b5ByTitle));

	ABST<Book> fullB3ByTitleForGetRight = new Node<Book>(byTitle, b3, b2ByTitle,
			new Node<Book>(byTitle, b4, leafByTitle, b5ByTitle));

	boolean testInsert(Tester t) {
		return t.checkExpect(this.leafByTitle.insert(this.b1), b1ByTitle)
				&& t.checkExpect(this.b1ByTitle.insert(this.b2),
						new Node<Book>(new BookByTitle(), this.b1, this.leafByTitle,
								new Node<Book>(new BookByTitle(), this.b2, this.leafByTitle, this.leafByTitle)))
				&& t.checkExpect(b1_B4ByTitle.insert(b2), b1_B4B2ByTitle)
				&& t.checkExpect(b1_B4ByTitle.insert(b5), b1_B4_B5ByTitle);
	}

	boolean testPresent(Tester t) {
		return t.checkExpect(leafByTitle.present(b1), false) && t.checkExpect(this.b1ByTitle.present(b1), true)
				&& t.checkExpect(this.b1_B4_B5ByTitle.present(b2), false)
				&& t.checkExpect(this.b1_B4B2ByTitle.present(b2), true)
				&& t.checkExpect(this.fullB3ByTitle.present(b4), true);
	}

	boolean testGetLeftMost(Tester t) {
		return t.checkExpect(b1ByTitle.getLeftMost(), b1) && t.checkExpect(fullB1ByTitle.getLeftMost(), b1)
				&& t.checkExpect(fullB3ByTitle.getLeftMost(), b1)
				&& t.checkExpect(this.fullB3ByTitleForGetLeft.getLeftMost(), b1);
	}

	boolean testGetRight(Tester t) {
		return t.checkExpect(this.b1ByTitle.getRight(), this.leafByTitle)
				&& t.checkExpect(this.fullB3ByTitle.getRight(), this.fullB3ByTitleRemoveLeftMost)
				&& t.checkExpect(this.fullB3ByTitleForGetLeft.getRight(), this.fullB3ByTitleForGetRight);
	}

	boolean testSameTree(Tester t) {
		return t.checkExpect(this.b1ByTitle.sameTree(this.leafByTitle), false)
				&& t.checkExpect(this.leafByTitle.sameTree(b1ByTitle), false)
				&& t.checkExpect(this.fullB1ByTitle.sameTree(fullB1ByTitle), true)
				&& t.checkExpect(this.fullB1ByTitle.sameTree(this.fullB3ByTitle), false);
	}

	boolean testSameData(Tester t) {
		return t.checkExpect(this.b1ByTitle.sameData(this.leafByTitle), false)
				&& t.checkExpect(this.leafByTitle.sameData(this.b1ByTitle), false)
				&& t.checkExpect(this.b1ByTitle.sameData(this.b1ByTitle), true)
				&& t.checkExpect(this.b1_B4B2ByTitle.sameData(this.b1_B4ByTitle), false)
				&& t.checkExpect(this.fullB1ByTitle.sameData(this.fullB3ByTitle), true);

	}

	boolean testBuildList(Tester t) {
		return t.checkExpect(this.leafByTitle.buildList(), new MtList<Book>())
				&& t.checkExpect(this.b1ByTitle.buildList(), new ConsLo<Book>(this.b1, new MtList<Book>()))
				&& t.checkExpect(this.fullB3ByTitle.buildList(),
						new ConsLo<Book>(this.b1, new ConsLo<Book>(this.b2, new ConsLo<Book>(this.b3,
								new ConsLo<Book>(this.b4, new ConsLo<Book>(this.b5, new MtList<Book>()))))));
	}
}

interface IList<T> {
	IList<T> filter(IPred<T> pred);

	IList<T> sort(Comparator<T> comp);

	IList<T> insert(Comparator<T> comp, T t);

	<U> IList<U> map(IFunc<T, U> f);

	<R> R foldr(IFunc2<T, R, R> f, R base);

	int length();
}

class MtList<T> implements IList<T> {
	MtList() {

	}

	public IList<T> filter(IPred<T> pred) {
		return this;
	}

	public IList<T> sort(Comparator<T> comp) {
		return this;
	}

	public IList<T> insert(Comparator<T> comp, T t) {
		return new ConsLo<T>(t, this);
	}

	public <U> IList<U> map(IFunc<T, U> f) {
		return new MtList<U>();
	}

	public <R> R foldr(IFunc2<T, R, R> f, R base) {
		return base;
	}

	public int length() {
		return 0;
	}

	public IList<T> merge(Comparator<T> comp, IList<T> other) {
		return other;
	}
}

class ConsLo<T> implements IList<T> {
	T first;
	IList<T> rest;

	ConsLo(T first, IList<T> rest) {
		this.first = first;
		this.rest = rest;
	}

	public IList<T> filter(IPred<T> pred) {
		if (pred.apply(this.first)) {
			return new ConsLo<T>(this.first, this.rest.filter(pred));
		} else {
			return this.rest.filter(pred);
		}
	}

	public IList<T> sort(Comparator<T> comp) {
		return this.rest.sort(comp).insert(comp, this.first);
	}

	public IList<T> insert(Comparator<T> comp, T t) {
		if (comp.compare(this.first, t) < 0) {
			return new ConsLo<T>(this.first, this.rest.insert(comp, t));
		} else {
			return new ConsLo<T>(t, this);
		}
	}

	public <U> IList<U> map(IFunc<T, U> f) {
		return new ConsLo<U>(f.apply(this.first), this.rest.map(f));
	}

	public <R> R foldr(IFunc2<T, R, R> f, R base) {
		return f.apply(this.first, this.rest.foldr(f, base));
	}

	public int length() {
		return 1 + this.rest.length();
	}
}

interface IPred<T> {
	boolean apply(T t);
}

interface IComp<T> {
	int compare(T t1, T t2);
}

interface IFunc<A, R> {
	R apply(A arg);
}

interface IFunc2<A1, A2, R> {
	R apply(A1 arg1, A2 arg2);
}