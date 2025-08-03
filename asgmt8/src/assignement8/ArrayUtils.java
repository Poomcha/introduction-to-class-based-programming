package assignement8;
import tester.*;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;

public class ArrayUtils {
	// EFFECT: Exchanges the values at the given two indexes in the given arr.
	public <T> void swap(ArrayList<T> arr, int index1, int index2) {
		arr.set(index1, arr.set(index1, arr.get(index2)));
	}

	// map
	public <T, U> ArrayList<U> map(ArrayList<T> arr, Function<T, U> func) {
		ArrayList<U> result = new ArrayList<U>();
		for (T t : arr) {
			result.add(func.apply(t));
		}
		return result;
	}

	// foldr
	public <T> T foldr(ArrayList<T> arr, BiFunction<T, T, T> func) {
		ArrayList<T> result = new ArrayList<T>();
		result.add(arr.getLast());

		ArrayList<T> temp = new ArrayList<T>(arr);
		temp.removeLast();

		int size = temp.size();

		for (int index = size; index > 0; index = index - 1) {
			result.set(0, func.apply(result.get(0), temp.get(index)));
		}

		return result.get(0);
	}

	// foldl
	public <T> T foldl(ArrayList<T> arr, BiFunction<T, T, T> func) {
		ArrayList<T> result = new ArrayList<T>();
		result.add(arr.get(0));

		ArrayList<T> temp = new ArrayList<T>(arr);
		temp.removeFirst();

		for (T t : temp) {
			result.set(0, func.apply(result.get(0), t));
		}

		return result.get(0);
	}

	// find
	// Returns index of first item matching predicate.
	// Returns -1 if there's no match.
	public <T> int find(ArrayList<T> arr, Predicate<T> whichOne) {
		return this.findHelper(arr, whichOne, 0);
	}

	public <T> int findHelper(ArrayList<T> arr, Predicate<T> whichOne, int index) {
		if (index >= arr.size()) {
			return -1;
		} else if (whichOne.test(arr.get(index))) {
			return index;
		} else {
			return this.findHelper(arr, whichOne, index + 1);
		}
	}

	// binary search
	public <T> int binarySearch(ArrayList<T> arr, T t, Comparator<T> comp) {
		return this.binarySearchHelper(arr, t, comp, 0, arr.size());
	}

	public <T> int binarySearchHelper(ArrayList<T> arr, T t, Comparator<T> comp, int lowId, int highId) {
		if (lowId >= highId) {
			return -1;
		}

		int midId = (lowId + highId) / 2;
		int compare = comp.compare(t, arr.get(midId));

		if (compare == 0) {
			return midId;
		} else if (compare > 0) {
			return this.binarySearchHelper(arr, t, comp, midId + 1, highId);
		} else {
			return this.binarySearchHelper(arr, t, comp, lowId, midId);
		}
	}

	// EFFECT: Sorts the given array
	public <T> void sort(ArrayList<T> arr, Comparator<T> comp) {
		this.sortHelper(arr, comp, 0);
	}

	public <T> void sortHelper(ArrayList<T> arr, Comparator<T> comp, int minId) {
		if (minId >= arr.size()) {
			return;
		} else {
			int minValueId = min(arr, comp);
			this.swap(arr, minId, minValueId);
			this.sortHelper(arr, comp, minId + 1);
		}
	}

	public <T> int min(ArrayList<T> arr, Comparator<T> comp) {
		T min = arr.get(0);
		int minIndex = 0;
		int size = arr.size();

		for (int index = 0; index < size; index++) {
			if (comp.compare(min, arr.get(index)) < 0) {
				minIndex = index;
			}
		}

		return minIndex;
	}

	<U> ArrayList<U> buildList(int n, Function<Integer, U> func) {
		ArrayList<U> result = new ArrayList<U>();
		for (int i = 0; i < n; i = i + 1) {
			result.add(func.apply(i));
		}
		return result;
	}
}

