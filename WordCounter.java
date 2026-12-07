import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * @author Seth Snowden, 12/6/2026
 *
 * Reads a text file into a List of words.
 *
 * Words are anything separated by white space. Commas, periods, question marks
 * and exclamation points are removed, and all words are lower-cased so the
 * counts are case insensitive.
 *
 * Usage: java WordCounter [file]   (defaults to sample.txt)
 */
public class WordCounter {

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
		System.out.println(words);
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
}
