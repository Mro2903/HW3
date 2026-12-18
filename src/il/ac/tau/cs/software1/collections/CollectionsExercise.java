package il.ac.tau.cs.software1.collections;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CollectionsExercise {

	/*
	 * @pre: mapsList != null && mapsList.size() > 0
	 * @post: the given list and the maps in it are not changed
	 */
	public static Map<Character, Integer> processDicts(List<Map<Character, Set<String>>> mapsList) { // Question 14
		Map<Character, Map<String, Integer>> countsByChar = new HashMap<>();
		Map<Character, Integer> result = new HashMap<>();

		for (Map<Character, Set<String>> dict : mapsList) {
			for (Map.Entry<Character, Set<String>> entry : dict.entrySet()) {
				Character key = entry.getKey();
				Set<String> values = entry.getValue();
				Map<String, Integer> stringCounts = countsByChar.computeIfAbsent(key, k -> new HashMap<>());
				int currentMax = result.getOrDefault(key, 0);
				if (values != null) {
					for (String s : values) {
						int newCount = stringCounts.getOrDefault(s, 0) + 1;
						stringCounts.put(s, newCount);
						if (newCount > currentMax) {
							currentMax = newCount;
						}
					}
				}
				result.put(key, currentMax);
			}
		}

		return result;
	}

	/*
	 * @pre: p is a prime number
	 * @pre: the numbers in lst are not negative
	 * @post: lst is not changed
	 */
	public static List<Integer> weirdSort(List<Integer> lst, int p) { // Question 15
		List<Integer> sorted = new ArrayList<>(lst);
		Collections.sort(sorted, new Comparator<Integer>() {
			@Override
			public int compare(Integer a, Integer b) {
				return Double.compare(Math.cos(a % p), Math.cos(b % p));
			}
		});
		return sorted;
	}
}
