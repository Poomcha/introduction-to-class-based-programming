import tester.*;

// to represent a list of Strings
interface ILoString {
	// combine all Strings in this list into one
	String combine();

	// produces a new list, sorted in alphabetical order, treating all Strings as if
	// they were given in all lowercase
	ILoString sort();
	ILoString sortHelper(ILoString sorted);
	ILoString insert(String word);
	
	// determines whether a list is sorted in alphabetical order, in a case-insensitive way
	boolean isSorted();
	boolean isSortedHelper(String word);
	
	// takes this list of Strings and a given list of Strings, and produces a list where
	// the first, third, fifth... elements are from this list, and the second, fourth,
	// sixth... elements are from the given list. Any “leftover” elements (when one list 
	// is longer than the other) should just be left at the end
	ILoString interleave(ILoString list);
	ILoString interleaveHelper(ILoString list1, ILoString list2);
	
	// determines if a list is empty
	boolean isEmpty();
	
	// takes this sorted list of Strings and a given sorted list of Strings, and produces 
	// a sorted list of Strings that contains all items in both original lists, including duplicates
	ILoString merge(ILoString list);
	ILoString mergeHelper(String first, ILoString rest);
	
	// produces a new list of Strings containing the same elements as this list of Strings, but in reverse order
	ILoString reverse();
	ILoString reverseHelper(ILoString reversed);
	
	// determines if this list contains pairs of identical strings, that is, the first and second strings
	// are the same, the third and fourth are the same, the fifth and sixth are the same, etc
	boolean isDoubledList();
	
	String getFirst();
	
	// determines whether this list contains the same words reading the list in either order
	boolean isPalindromeList();
	boolean isPalindromeListHelper(ILoString reversed);
	
	ILoString getRest();
}

// to represent an empty list of Strings
class MtLoString implements ILoString {
	MtLoString() {
	}

	// combine all Strings in this list into one
	public String combine() {
		return "";
	}
	
	// alphabetically sort a strings list
	public ILoString sort() {
		return new MtLoString();
	}
	
	public ILoString sortHelper(ILoString sorted) {
		return sorted;
	}
	
	public ILoString insert(String word) {
		return new ConsLoString(word, new MtLoString());
	}
	
	public boolean isSorted() {
		return true;
	}
	
	public boolean isSortedHelper(String word) {
		return true;
	}
	
	public ILoString interleave(ILoString list) {
		return list;
	}
	
	public ILoString interleaveHelper(ILoString list1, ILoString list2) {
		if (list1.isEmpty()) {
			return list2;
		} else {
			return list1;
		}
	}
	
	public boolean isEmpty() {
		return true;
	}
	
	public ILoString merge(ILoString list) {
		return list;
	}
	
	public ILoString mergeHelper(String first, ILoString rest) {
		return new ConsLoString(first, rest);
	}
	
	public ILoString reverse() {
		return new MtLoString();
	}
	
	public ILoString reverseHelper(ILoString reversed) {
		return reversed;
	}
	
	public boolean isDoubledList() {
		return false;
	}
	
	public String getFirst() {
		return "";
	}
	
	public boolean isPalindromeList() {
		return false;
	}
	
	public boolean isPalindromeListHelper(ILoString reversed) {
		if (reversed.isEmpty()) {
			return true;
		} else {
			return false;
		}
	}
	
	public ILoString getRest() {
		return new MtLoString();
	}
}

// to represent a nonempty list of Strings
class ConsLoString implements ILoString {
	String first;
	ILoString rest;

	ConsLoString(String first, ILoString rest) {
		this.first = first;
		this.rest = rest;
	}

	/*
	 * TEMPLATE FIELDS: 
	 * ... this.first ... -- String
	 * ... this.rest ...  -- ILoString
	 * 
	 * METHODS 
	 * ... this.combine() ... -- String
	 * ... this.sort()    ... -- ILoString
	 * ... this.sortHelper(ILoString) ... -- ILoString 
	 * ... this.insert(String) ... -- ILoString
	 * ... this.sort() ... -- boolean
	 * ... this.sortHelper(boolean) ... -- boolean
	 * ... this.interleave(ILoString) ... -- ILoString
	 * ... this.interleaveHelper(ILoString ILoString) ... -- ILoString
	 * ... this.merge(ILoString) ...  -- ILoString
	 * ... this.mergeHelper(ILoString ILoString String) ... -- ILoString
	 * ... this.reverse() ... -- ILoString
	 * ... this.reverseHelper(ILoString) ... -- ILoString
	 * ... this.isDoubledList() ... -- ILoString
	 * ... this.isPalindromeList() ... -- boolean
	 * ... this.isPalindromeListHelper(ILoString) ... -- boolean
	 * 
	 * METHODS FOR FIELDS 
	 * ... this.first.concat(String) ...    -- String 
	 * ... this.first.compareTo(String) ... -- int 
	 * ... this.rest.combine() ...          -- String
	 * ... this.rest.sort() ...             -- ILoString
	 * ... this.rest.sortHelper(ILoString) ...  -- ILoString
	 * ... this.rest.insert(String) ....         -- ILoString
	 * ... this.rest.sort() ...             -- boolean
	 * ... this.rest.sortHelper(String) ... -- boolean
	 * ... this.rest.interleave(ILoString) ... -- ILoString
	 * ... this.rest.interleaveHelper(ILoString ILoString) ... -- ILoString
	 * ... this.rest.merge(ILoString) ...  -- ILoString
	 * ... this.rest.mergeHelper(ILoString ILoString String) ... -- ILoString
	 * ... this.rest.reverse() ... -- ILoString
	 * ... this.rest.reverseHelper(ILoString) ... -- ILoString
	 * ... this.rest.isDoubledList() ... -- ILoString
	 * ... this.rest.isPalindromeList() ... -- boolean
	 * ... this.rest.isPalindromListHelper(ILoString) ... -- boolean
	 *
	 */

	// combine all Strings in this list into one
	public String combine() {
		return this.first.concat(this.rest.combine());
	}
	
	// alphabetically sort a strings list
	public ILoString sort() {
    	return this.rest.sortHelper(new ConsLoString(this.first, new MtLoString()));
	}
	
	public ILoString sortHelper(ILoString sorted) {
		return this.rest.sortHelper(sorted.insert(this.first));
	}
	
	public ILoString insert(String word) {
		if (this.first.toLowerCase().compareTo(word.toLowerCase()) < 0) {
    		return new ConsLoString(this.first, this.rest.insert(word));
    	} else {
    		return new ConsLoString(word, new ConsLoString(this.first, this.rest));
    	}
	}
	
	// determines if a list is sorted alphabetically
	public boolean isSorted() {
		return this.rest.isSortedHelper(this.first);
	}
	
	public boolean isSortedHelper(String word) {
		if (this.first.compareToIgnoreCase(word) < 0) {
			return false;
		} else {
			return this.rest.isSortedHelper(this.first);
		}
	}
	
	// produce a list interleaving with an other list
	public ILoString interleave(ILoString list) {
		return new ConsLoString(this.first, this.interleaveHelper(this.rest, list));
	}
	
	public ILoString interleaveHelper(ILoString list1, ILoString list2) {
		return list2.interleave(list1);
	}
	
	public boolean isEmpty() {
		return false;
	}
	
	// merge 2 sorted list in a sorted list
	public ILoString merge(ILoString list) {
		return list.mergeHelper(this.first, this.rest);
	}
	
	public ILoString mergeHelper(String first, ILoString rest) {
		if (this.first.compareToIgnoreCase(first) > 0) {
			return new ConsLoString(first, rest.mergeHelper(this.first, this.rest));
		} else {
			return new ConsLoString(this.first, this.rest.mergeHelper(first, rest));
		}
	}
	
	// reverse a list of string
	public ILoString reverse() {
		return this.rest.reverseHelper(new ConsLoString(this.first, new MtLoString()));
	}
	
	public ILoString reverseHelper(ILoString reversed) {
		return this.rest.reverseHelper(new ConsLoString(this.first, reversed));
	}
	
	// determines if this list contains pairs of identical strings
	public boolean isDoubledList() {
		if (this.first.equals(this.rest.getFirst())) {
			return true;
		} else {
			return this.rest.isDoubledList();
		}
	}
	
	// return first
	public String getFirst() {
		return this.first;
	}
	
	// determines if this list is a palindrome
	public boolean isPalindromeList() {
		return this.isPalindromeListHelper(this.reverse());
	}
	
	public boolean isPalindromeListHelper(ILoString reversed) {
		if (this.getFirst().equals(reversed.getFirst())) {
			return this.rest.isPalindromeListHelper(reversed.getRest());
		} else {
			return false;
		}
	}
	
	// return rest
	public ILoString getRest() {
		return this.rest;
	}
}

// to represent examples for lists of strings
class ExamplesStrings {

	ILoString mary = new ConsLoString("Mary ", new ConsLoString("had ",
			new ConsLoString("a ", new ConsLoString("little ", new ConsLoString("lamb.", new MtLoString())))));
	
	ILoString bdac = new ConsLoString("b", 
    		new ConsLoString("d", 
    				new ConsLoString("a", 
    						new ConsLoString("c", new MtLoString()))));
    ILoString abcd = new ConsLoString("a", 
    		new ConsLoString("b", 
    				new ConsLoString("c", 
    						new ConsLoString("d", new MtLoString()))));
    ILoString aabbccdd = new ConsLoString("a", new ConsLoString("a", 
    		new ConsLoString("b", new ConsLoString("b", 
    				new ConsLoString("c", new ConsLoString("c", 
    						new ConsLoString("d", new ConsLoString("d", 
    								new MtLoString()))))))));
    ILoString x = new ConsLoString("x", new MtLoString());
    ILoString axbcd = new ConsLoString("a", new ConsLoString("x", new ConsLoString("b", 
    		new ConsLoString("c", new ConsLoString("d", new MtLoString())))));
    
    ILoString abcdx = new ConsLoString("a", 
    		new ConsLoString("b", 
    				new ConsLoString("c", 
    						new ConsLoString("d", 
    								new ConsLoString("x", new MtLoString())))));
    ILoString dcba = new ConsLoString("d", 
    		new ConsLoString("c", 
    				new ConsLoString("b", 
    						new ConsLoString("a", new MtLoString()))));
    ILoString abccd = new ConsLoString("a", 
    		new ConsLoString("b", 
    				new ConsLoString("c", new ConsLoString("c", new ConsLoString("d", new MtLoString())))));
    
    ILoString aba = new ConsLoString("a", new ConsLoString("b", new ConsLoString("a", new MtLoString())));
    ILoString abba = new ConsLoString("a", new ConsLoString("b", new ConsLoString("b", new ConsLoString("a", new MtLoString()))));

	// test the method combine for the lists of Strings
	boolean testCombine(Tester t) {
		return t.checkExpect(mary.combine(), "Mary had a little lamb.");
	}
	
	// test the sort method
	boolean testSort(Tester t) {
    	return 
    			t.checkExpect(bdac.sort(), abcd) &&
    			t.checkExpect(abcd.sort(), abcd) &&
    			t.checkExpect(new MtLoString().sort(), new MtLoString()) &&
    			t.checkExpect(x.sort(), x);
    }
	
	// test the isSorted method
	boolean testIsSorted(Tester t) {
		return t.checkExpect(bdac.isSorted(), false)
				&& t.checkExpect(abcd.isSorted(), true)
				&& t.checkExpect(new MtLoString().isSorted(), true)
				&& t.checkExpect(x.isSorted(), true);
	}
	
	// test the interleave method 
	boolean testInterleave(Tester t) {
		return t.checkExpect(abcd.interleave(abcd), aabbccdd)
				&& t.checkExpect(abcd.interleave(x), axbcd)
				&& t.checkExpect(x.interleave(new MtLoString()), x)
				&& t.checkExpect(new MtLoString().interleave(x), x)
				&& t.checkExpect(new MtLoString().interleave(new MtLoString()), new MtLoString());
	}
	
	// test the merge method
	boolean testMerge(Tester t) {
		return t.checkExpect(new MtLoString().merge(new MtLoString()), new MtLoString())
				&& t.checkExpect(new MtLoString().merge(x), x)
				&& t.checkExpect(x.merge(new MtLoString()), x)
				&& t.checkExpect(abcd.merge(abcd), aabbccdd)
				&& t.checkExpect(x.merge(abcd),	abcdx);
	}
	
	// test reverse method
	boolean testReverse(Tester t) {
		return t.checkExpect(new MtLoString().reverse(), new MtLoString())
				&& t.checkExpect(x.reverse(), x)
				&& t.checkExpect(abcd.reverse(), dcba);
	}
	
	// test isDoubledList method
	boolean testIsDoubledList(Tester t) {
		return t.checkExpect(new MtLoString().isDoubledList(), false)
				&& t.checkExpect(x.isDoubledList(), false)
				&& t.checkExpect(abcd.isDoubledList(), false)
				&& t.checkExpect(aabbccdd.isDoubledList(), true)
				&& t.checkExpect(abccd.isDoubledList(), true);
	}
	
	// test isPalindromeList method
	boolean testIsPalindromeList(Tester t) {
		return t.checkExpect(new MtLoString().isPalindromeList(), false)
				&& t.checkExpect(x.isPalindromeList(), true)
				&& t.checkExpect(abcd.isPalindromeList(), false)
				&& t.checkExpect(aba.isPalindromeList(), true)
				&& t.checkExpect(abba.isPalindromeList(), true);
	}
}
