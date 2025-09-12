package assignement8;

import java.util.function.Predicate;

import tester.*;

public class Deque<T> {
	Sentinel<T> header;

	public Deque(Sentinel<T> header) {
		this.header = header;
	}

	public Deque() {
		this.header = new Sentinel<T>();
	}

	public int size() {
		return this.header.size();
	}

	public void addAtHead(T t) {
		this.header.addAtHead(t);
	}

	public void addAtTail(T t) {
		this.header.addAtTail(t);
	}

	public T removeFromHead() {
		return this.header.removeFromHeadHelper();
	}

	public T removeFromTail() {
		return this.header.removeFromTailHelper();
	}

	public ANode<T> find(Predicate<T> pred) {
		return this.header.find(pred);
	}

	public void removeNode(Node<T> node) {
		node.extract();
	}

	public boolean isEmpty() {
		return this.header.isEmptyHelper();
	}

	public boolean contains(T t) {
		return this.header.containsHelper(t);
	}
}

class EqualsPredicate<T> implements Predicate<T> {
	T data;

	EqualsPredicate(T data) {
		this.data = data;
	}

	public boolean test(T t) {
		return this.data.equals(t);
	}
}

abstract class ANode<T> {
	ANode<T> next;
	ANode<T> prev;

	ANode(ANode<T> next, ANode<T> prev) {
		this.next = next;
		this.prev = prev;
	}

	ANode() {
		this.prev = this;
		this.next = this;
	}

	public void insert(ANode<T> prev, ANode<T> next) {
		if (prev == null || next == null) {
			throw new IllegalArgumentException("Previous or Next Node argument is null.");
		}

		this.prev = prev;
		this.next = next;
		prev.updateNext(this);
		next.updatePrev(this);
	}

	public void updatePrev(ANode<T> prev) {
		this.prev = prev;
	}

	public void updateNext(ANode<T> next) {
		this.next = next;
	}

	abstract int size();

	abstract int sizeHelper();

	abstract void addAtHead(T t);

	abstract void addAtTail(T t);

	abstract T removeFromHeadHelper();

	abstract T removeFromTailHelper();

	abstract T extract();

	abstract ANode<T> find(Predicate<T> pred);

	abstract ANode<T> findHelper(Predicate<T> pred);
}

class Sentinel<T> extends ANode<T> {
	Sentinel(ANode<T> first, ANode<T> last) {
		super(first, last);
	}

	Sentinel() {
		super();
	}

	public int size() {
		return this.next.sizeHelper();
	}

	public int sizeHelper() {
		return 0;
	}

	public void addAtHead(T t) {
		this.next = new Node<T>(t, this.next, this);
	}

	public void addAtTail(T t) {
		this.prev = new Node<T>(t, this, this.prev);
	}

	public T removeFromHeadHelper() {
		if (this.next == this) {
			throw new RuntimeException("Can't remove from empty list.");
		} else {
			return this.next.removeFromHeadHelper();
		}
	}

	public T removeFromTailHelper() {
		if (this.prev == this) {
			throw new RuntimeException("Can't remove from empty list.");
		} else {
			return this.prev.removeFromTailHelper();
		}
	}

	public T extract() {
		throw new RuntimeException("Can't extract from Sentinel.");
	}

	public ANode<T> find(Predicate<T> pred) {
		return this.next.findHelper(pred);
	}

	public ANode<T> findHelper(Predicate<T> pred) {
		return null;
	}

	public boolean isEmptyHelper() {
		return this.equals(this.next) && this.equals(this.prev);
	}

	public boolean containsHelper(T t) {
		ANode<T> findee = this.find(new EqualsPredicate<T>(t));
		if (findee == null) {
			return false;
		} else {
			return true;
		}
	}
}

class Node<T> extends ANode<T> {
	T data;

	Node(T data) {
		super(null, null);

		this.data = data;
	}

	Node(T data, ANode<T> next, ANode<T> prev) {
		super(next, prev);

		this.data = data;

		this.insert(this.prev, this.next);
	}

	public int size() {
		throw new RuntimeException("Can't get size of a node.");
	}

	public int sizeHelper() {
		return 1 + this.next.sizeHelper();
	}

	public void addAtHead(T t) {
		throw new RuntimeException("Can't add to head of a node.");
	}

	public void addAtTail(T t) {
		throw new RuntimeException("Can't add at tail of a node.");
	}

	public T removeFromHeadHelper() {
		return this.extract();
	}

	public T removeFromTailHelper() {
		return this.extract();
	}

	public T extract() {
		this.next.prev = this.prev;
		this.prev.next = this.next;

		return this.data;
	}

	public ANode<T> find(Predicate<T> pred) {
		throw new RuntimeException("Can't find from Node.");
	}

	public ANode<T> findHelper(Predicate<T> pred) {
		if (pred.test(this.data)) {
			return this;
		} else {
			return this.next.findHelper(pred);
		}
	}
}

class ExamplesDeque {
	// Mt
	Deque<String> deque1 = new Deque<String>();
	// Ordered
	Sentinel<String> orderedSentinel = new Sentinel<String>();
	Node<String> abc = new Node<String>("abc", orderedSentinel, orderedSentinel);
	Node<String> bcd = new Node<String>("bcd", orderedSentinel, abc);
	Node<String> cde = new Node<String>("cde", orderedSentinel, bcd);
	Node<String> def = new Node<String>("def", orderedSentinel, cde);
	Deque<String> deque2 = new Deque<String>(orderedSentinel);
	// Unordered
	Sentinel<String> unorderedSentinel = new Sentinel<String>();
	Node<String> opq = new Node<String>("opq", unorderedSentinel, unorderedSentinel);
	Node<String> nop = new Node<String>("nop", unorderedSentinel, opq);
	Node<String> xyz = new Node<String>("xyz", unorderedSentinel, nop);
	Node<String> efg = new Node<String>("efg", unorderedSentinel, xyz);
	Deque<String> deque3 = new Deque<String>(unorderedSentinel);
	// 1 element
	Sentinel<String> oneElmtSentinel = new Sentinel<String>();
	Node<String> lonely = new Node<String>("lonely", oneElmtSentinel, oneElmtSentinel);
	Deque<String> deque4 = new Deque<String>(oneElmtSentinel);

	void testSize(Tester t) {
		t.checkExpect(this.deque1.size(), 0);
		t.checkExpect(this.deque4.size(), 1);
		t.checkExpect(this.deque2.size(), 4);
	}

	void testAddToHead(Tester t) {
		//
		Deque<Integer> temp = new Deque<Integer>();

		Sentinel<Integer> twoSentinel = new Sentinel<Integer>();
		Node<Integer> nodeTwo = new Node<Integer>(2, twoSentinel, twoSentinel);
		Deque<Integer> two = new Deque<Integer>(twoSentinel);

		Sentinel<Integer> oneTwoSentinel = new Sentinel<Integer>();
		Node<Integer> node1OneTwo = new Node<Integer>(1, oneTwoSentinel, oneTwoSentinel);
		Node<Integer> node2OneTwo = new Node<Integer>(2, oneTwoSentinel, node1OneTwo);
		Deque<Integer> oneTwo = new Deque<Integer>(oneTwoSentinel);

		//
		temp.addAtHead(2);
		t.checkExpect(temp, two);

		temp.addAtHead(1);
		t.checkExpect(temp, oneTwo);
	}

	void testAddToTail(Tester t) {
		//
		Deque<Integer> temp = new Deque<Integer>();

		Sentinel<Integer> twoSentinel = new Sentinel<Integer>();
		Node<Integer> nodeTwo = new Node<Integer>(2, twoSentinel, twoSentinel);
		Deque<Integer> two = new Deque<Integer>(twoSentinel);

		Sentinel<Integer> twoOneSentinel = new Sentinel<Integer>();
		Node<Integer> node2TwoOne = new Node<Integer>(2, twoOneSentinel, twoOneSentinel);
		Node<Integer> node1TwoOne = new Node<Integer>(1, twoOneSentinel, node2TwoOne);
		Deque<Integer> twoOne = new Deque<Integer>(twoOneSentinel);

		//
		temp.addAtTail(2);
		t.checkExpect(temp, two);

		temp.addAtTail(1);
		t.checkExpect(temp, twoOne);
	}

	void testRemoveFromHead(Tester t) {
		//
		Deque<Integer> temp = new Deque<Integer>();

		Sentinel<Integer> twoSentinel = new Sentinel<Integer>();
		Node<Integer> nodeTwo = new Node<Integer>(2, twoSentinel, twoSentinel);
		Deque<Integer> two = new Deque<Integer>(twoSentinel);

		Sentinel<Integer> twoOneSentinel = new Sentinel<Integer>();
		Node<Integer> node2TwoOne = new Node<Integer>(2, twoOneSentinel, twoOneSentinel);
		Node<Integer> node1TwoOne = new Node<Integer>(1, twoOneSentinel, node2TwoOne);
		Deque<Integer> twoOne = new Deque<Integer>(twoOneSentinel);

		Sentinel<Integer> oneSentinel = new Sentinel<Integer>();
		Node<Integer> nodeOne = new Node<Integer>(1, oneSentinel, oneSentinel);
		Deque<Integer> one = new Deque<Integer>(oneSentinel);

		t.checkExpect(two.removeFromHead(), 2);
		t.checkExpect(two, temp);

		t.checkExpect(twoOne.removeFromHead(), 2);
		t.checkExpect(twoOne, one);
	}

	void testRemoveFromTail(Tester t) {
		//
		Deque<Integer> temp = new Deque<Integer>();

		Sentinel<Integer> twoSentinel = new Sentinel<Integer>();
		Node<Integer> nodeTwo = new Node<Integer>(2, twoSentinel, twoSentinel);
		Deque<Integer> two = new Deque<Integer>(twoSentinel);

		Sentinel<Integer> twoOneSentinel = new Sentinel<Integer>();
		Node<Integer> node2TwoOne = new Node<Integer>(2, twoOneSentinel, twoOneSentinel);
		Node<Integer> node1TwoOne = new Node<Integer>(1, twoOneSentinel, node2TwoOne);
		Deque<Integer> twoOne = new Deque<Integer>(twoOneSentinel);

		Sentinel<Integer> twoSentinel2 = new Sentinel<Integer>();
		Node<Integer> node2 = new Node<Integer>(2, twoSentinel2, twoSentinel2);
		Deque<Integer> two2 = new Deque<Integer>(twoSentinel2);

		t.checkExpect(two.removeFromTail(), 2);
		t.checkExpect(two, temp);

		t.checkExpect(twoOne.removeFromTail(), 1);
		t.checkExpect(twoOne, two2);
	}

	void testFind(Tester t) {
		class FindCDE implements Predicate<String> {
			public boolean test(String s) {
				return "cde".equals(s);
			}
		}

		class FindGTE implements Predicate<String> {
			public boolean test(String s) {
				return "gte".equals(s);
			}
		}

		t.checkExpect(this.deque2.find(new FindCDE()), cde);
		t.checkExpect(this.deque2.find(new FindGTE()), null);
		t.checkExpect(this.deque4.find(new FindCDE()), null);
		t.checkExpect(this.deque3.find(new FindCDE()), null);
	}
}