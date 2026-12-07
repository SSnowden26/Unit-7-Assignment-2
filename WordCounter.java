import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.TreeMap;

/**
 * @author Seth Snowden, 12/6/2026
 *
 * Reads a text file into a List of words, then counts how often each word
 * occurs using a TreeMap and then a HashMap, timing each one. For each map it
 * prints the 5 most frequent words longer than 6 characters.
 *
 * Words are anything separated by white space. Commas, periods, question marks
 * and exclamation points are removed, and all words are lower-cased so the
 * counts are case insensitive.
 *
 * Usage: java WordCounter [file]   (defaults to sample.txt)
 */
public class WordCounter {
	private static final int TOP_COUNT = 5;
	private static final int MIN_LENGTH = 7; // "longer than 6 characters"

	public static void main(String[] args) {
		String fileName = args.length > 0 ? args[0] : "sample.txt";

		List<String> words;
		try {
			words = readWords(fileName);
		} catch (FileNotFoundException e) {
			System.out.println("Could not open " + fileName);
			return;
		}
		System.out.println("Read " + words.size() + " words from " + fileName);
		System.out.println();

		long start = System.nanoTime();
		Map<String, Integer> treeCounts = countWords(words, new TreeMap<>());
		System.out.println("TreeMap top " + TOP_COUNT + ":");
		printTop(treeCounts);
		long treeTime = System.nanoTime() - start;
		System.out.printf("TreeMap time: %.3f ms%n%n", treeTime / 1_000_000.0);

		start = System.nanoTime();
		Map<String, Integer> hashCounts = countWords(words, new HashMap<>());
		System.out.println("HashMap top " + TOP_COUNT + ":");
		printTop(hashCounts);
		long hashTime = System.nanoTime() - start;
		System.out.printf("HashMap time: %.3f ms%n", hashTime / 1_000_000.0);
	}

	/**
	 * Reads every white-space separated word from a file, strips , . ? and !,
	 * and lower-cases it. Tokens that were only punctuation are skipped.
	 * @param fileName file to read
	 * @return the words, in file order
	 * @throws FileNotFoundException if the file can't be opened
	 */
	public static List<String> readWords(String fileName) throws FileNotFoundException {
		List<String> words = new ArrayList<>();
		try (Scanner in = new Scanner(new File(fileName), "UTF-8")) {
			while (in.hasNext()) {
				String word = in.next().replaceAll("[,.?!]", "").toLowerCase();
				if (!word.isEmpty()) {
					words.add(word);
				}
			}
		}
		return words;
	}

	/**
	 * Counts each word's occurrences into the given (empty) map.
	 * @param words  words to count
	 * @param counts map to fill, such as a new TreeMap or HashMap
	 * @return the filled map
	 */
	public static Map<String, Integer> countWords(List<String> words, Map<String, Integer> counts) {
		for (String word : words) {
			counts.merge(word, 1, Integer::sum);
		}
		return counts;
	}

	/**
	 * Prints the TOP_COUNT most frequent words longer than 6 characters.
	 * Keeps a small sorted list of the best entries seen so far, so the map
	 * is only walked once.
	 * @param counts word counts
	 */
	public static void printTop(Map<String, Integer> counts) {
		List<Map.Entry<String, Integer>> top = new ArrayList<>();
		for (Map.Entry<String, Integer> entry : counts.entrySet()) {
			if (entry.getKey().length() < MIN_LENGTH) {
				continue;
			}
			int i = top.size();
			while (i > 0 && isBetter(entry, top.get(i - 1))) {
				i--;
			}
			if (i < TOP_COUNT) {
				top.add(i, entry);
				if (top.size() > TOP_COUNT) {
					top.remove(TOP_COUNT);
				}
			}
		}
		for (Map.Entry<String, Integer> entry : top) {
			System.out.println("  " + entry.getKey() + ": " + entry.getValue());
		}
	}

	/** Higher count wins; ties go to the alphabetically earlier word. */
	private static boolean isBetter(Map.Entry<String, Integer> a, Map.Entry<String, Integer> b) {
		int byCount = Integer.compare(a.getValue(), b.getValue());
		return byCount > 0 || (byCount == 0 && a.getKey().compareTo(b.getKey()) < 0);
	}
}
