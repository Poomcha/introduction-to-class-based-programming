package assignement8;

import tester.*;

import java.util.*;
import java.util.function.Predicate;

import assignement8.ArrayUtils;

/**
 * A class that defines a new permutation code, as well as methods for encoding
 * and decoding of the messages that use this code.
 */
class PermutationCode {
	// The original list of characters to be encoded
	ArrayList<Character> alphabet = new ArrayList<Character>(Arrays.asList('a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i',
			'j', 'k', 'l', 'm', 'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'));

	ArrayList<Character> code = new ArrayList<Character>(26);

	ArrayUtils arrayUtils;

	// A random number generator
	Random rand = new Random();

	// Create a new instance of the encoder/decoder with a new permutation code
	PermutationCode() {
		this.code = this.initEncoder();

		this.arrayUtils = new ArrayUtils();
	}

	// Create a new instance of the encoder/decoder with the given code
	PermutationCode(ArrayList<Character> code) {
		this.code = code;

		this.arrayUtils = new ArrayUtils();
	}

	// Initialize the encoding permutation of the characters
	ArrayList<Character> initEncoder() {
		ArrayList<Character> temp = new ArrayList<Character>(this.alphabet);
		ArrayList<Character> code = new ArrayList<Character>();

		while (temp.size() > 0) {
			code.add(temp.remove(rand.nextInt(temp.size())));
		}

		return code;
	}

	// produce an encoded String from the given String
	String encode(String source) {
		String result = "";

		for (Character c : source.toCharArray()) {
			result = result.concat(this.code.get(this.alphabet.indexOf(c)).toString());
		}

		return result;
	}

	// produce a decoded String from the given String
	String decode(String code) {
		String result = "";

		for (Character c : code.toCharArray()) {
			result = result.concat(this.alphabet.get(this.code.indexOf(c)).toString());
		}

		return result;
	}
}

class SameCharacter implements Predicate<Character> {
	Character toFind;

	SameCharacter(Character toFind) {
		this.toFind = toFind;
	}

	public boolean test(Character c) {
		return toFind == c;
	}
}

class ExamplesPermutationCode {
	String testCode = "zyxwvutsrqponmlkjihgfedcba";

	ArrayList<Character> code = new ArrayList<Character>();
	PermutationCode pC;

	ExamplesPermutationCode() {
		this.initPermutation();
		this.pC = new PermutationCode(this.code);
	}

	void initPermutation() {
		for (Character c : testCode.toCharArray()) {
			code.add(c);
		}
	}

	void testDecode(Tester t) {
		t.checkExpect(this.pC.decode(testCode), "abcdefghijklmnopqrstuvwxyz");
	}

	void testEncode(Tester t) {
		t.checkExpect(this.pC.encode(testCode), "abcdefghijklmnopqrstuvwxyz");
	}

	// Just to visualise code
	void testInitEncode(Tester t) {
		PermutationCode randomPC = new PermutationCode();
		t.checkExpect(randomPC.code, null);
	}

}