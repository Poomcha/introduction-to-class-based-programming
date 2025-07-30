package asgmt7;

import java.util.function.Predicate;

import tester.*;

class Course {
	String name;
	Instructor prof;
	MutableList<Student> students;

	Course(String name, Instructor prof) {
		this.name = name;
		this.prof = prof;
		this.students = new MutableList<Student>(new MtMutableLo<Student>());

		this.prof.updateCourse(this);
	}

	public boolean sameCourse(Course other) {
		return this.name.equals(other.name) && other.prof.sameInstructor(this.prof);
	}
}

class Instructor {
	String name;
	MutableList<Course> courses;

	Instructor(String name) {
		this.name = name;
		this.courses = new MutableList<Course>(new MtMutableLo<Course>());
	}

	public boolean sameInstructor(Instructor other) {
		return this.name.equals(other.name);
	}

	public void updateCourse(Course c) {
		this.courses.add(c);
	}

	// determines if s is in more than one course of this instructor
	public boolean dejavu(Student s) {
		return this.courses.dejavu(s);
	}
}

class Student {
	String name;
	int id;
	MutableList<Course> courses;

	Student(String name, int id) {
		this.name = name;
		this.id = id;
		this.courses = new MutableList<Course>(new MtMutableLo<Course>());
	}

	public boolean sameStudent(Student other) {
		return this.name.equals(other.name) && this.id == other.id;
	}

	// Enroll a student in a course
	public void enroll(Course c) {
		// Add this student to courses
		c.students.add(this);
		// Add course to this student
		this.courses.add(c);
	}

	public boolean classmates(Student other) {
		return other.courses.classmatesHelper(this.courses);
	}
}

class ExamplesRegistrar {
	Student bob = new Student("Bob", 21);
	Student alice = new Student("Alice", 35);
	Student harry = new Student("Harry", 65);
	Student jack = new Student("Jack", 7);
	Student ben = new Student("Ben", 99);

	Instructor matthew = new Instructor("Matthew");
	Instructor barnabe = new Instructor("Barnabe");

	Course math = new Course("Math", matthew);
	Course english = new Course("English", barnabe);
	Course french = new Course("French", barnabe);
	Course trigo = new Course("Trigonometry", matthew);

	void updateEnroll() {
		bob.enroll(french);
		bob.enroll(english);
		alice.enroll(english);
		harry.enroll(math);
		harry.enroll(trigo);
		jack.enroll(math);
		ben.enroll(french);
		ben.enroll(math);
		ben.enroll(trigo);
		return;
	}

	void testClassmates(Tester t) {
		this.updateEnroll();

		t.checkExpect(bob.classmates(alice), true);
		t.checkExpect(bob.classmates(harry), false);
	}

	void testDejavu(Tester t) {
		this.updateEnroll();

		t.checkExpect(matthew.dejavu(bob), false);
		t.checkExpect(barnabe.dejavu(bob), true);
		t.checkExpect(matthew.dejavu(alice), false);
		t.checkExpect(barnabe.dejavu(ben), false);
		t.checkExpect(matthew.dejavu(ben), true);
	}
}

interface IMutableList<T> {
	// add an item to the list (front)
	void add(T t);

	// determines if this list has 1 specific item common with other list
	boolean classmatesHelper(MutableList<Course> other);

	// determines if an item is present in a list based on a predicate
	boolean present(T t, Predicate<T> pred);

	//
	boolean dejavu(Student s);
}

class MutableList<T> implements IMutableList<T> {
	Sentinel<T> sentinel;

	MutableList(AList<T> list) {
		this.sentinel = new Sentinel<T>(list);
	}

	public void add(T t) {
		this.sentinel.addHelper(t);
	}

	public boolean classmatesHelper(MutableList<Course> other) {
		return this.sentinel.classmatesHelper(other.sentinel);
	}

	public boolean present(T t, Predicate<T> pred) {
		return this.sentinel.presentHelper(t, pred);
	}

	public boolean dejavu(Student s) {
		return this.sentinel.dejavuHelper(s, 0);
	}
}

abstract class AList<T> {
	abstract boolean classmatesHelper(AList<Course> other);

	abstract boolean presentHelper(T t, Predicate<T> pred);

	abstract boolean dejavuHelper(Student s, int occ);
}

abstract class ANode<T> extends AList<T> {
	AList<T> rest;

	ANode(AList<T> rest) {
		this.rest = rest;
	}
}

class Sentinel<T> extends ANode<T> {
	Sentinel(AList<T> rest) {
		super(rest);
	}

	public void addHelper(T t) {
		this.rest = new ConsMutableLo<T>(t, this.rest);
	}

	public boolean classmatesHelper(AList<Course> other) {
		return this.rest.classmatesHelper(other);
	}

	public boolean presentHelper(T t, Predicate<T> pred) {
		return this.rest.presentHelper(t, pred);
	}

	public boolean dejavuHelper(Student s, int occ) {
		return this.rest.dejavuHelper(s, occ);
	}
}

class ConsMutableLo<T> extends ANode<T> {
	T data;

	ConsMutableLo(T data, AList<T> rest) {
		super(rest);

		this.data = data;
	}

	public boolean classmatesHelper(AList<Course> other) {
		return other.presentHelper((Course) this.data, new SameCoursePredicate((Course) this.data))
				|| this.rest.classmatesHelper(other);
	}

	public boolean presentHelper(T t, Predicate<T> pred) {
		if (pred.test(this.data)) {
			return true;
		} else {
			return this.rest.presentHelper(t, pred);
		}
	}

	public boolean dejavuHelper(Student s, int occ) {
		if (((Course) this.data).students.present(s, new SameStudentPredicate(s))) {
			return this.rest.dejavuHelper(s, occ + 1);
		} else {
			return this.rest.dejavuHelper(s, occ);
		}
	}
}

class MtMutableLo<T> extends AList<T> {
	MtMutableLo() {
	}

	public boolean classmatesHelper(AList<Course> other) {
		return false;
	}

	public boolean presentHelper(T t, Predicate<T> pred) {
		return false;
	}

	public boolean dejavuHelper(Student s, int occ) {
		return occ > 1;
	}
}

class SameCoursePredicate implements Predicate<Course> {
	Course c1;

	SameCoursePredicate(Course c1) {
		this.c1 = c1;
	}

	public boolean test(Course c2) {
		return this.c1.sameCourse(c2);
	}
}

class SameStudentPredicate implements Predicate<Student> {
	Student s1;

	SameStudentPredicate(Student s1) {
		this.s1 = s1;
	}

	public boolean test(Student s2) {
		return this.s1.sameStudent(s2);
	}
}