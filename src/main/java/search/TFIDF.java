package search;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import model.DocumentData;

public class TFIDF {
	public static double calculateTermFrequency(List<String> words, String term) {
		if (words == null || words.isEmpty()) {
			return 0.0;
		}
		long cnt = 0;
		for(String word: words) {
			if(term.equalsIgnoreCase(word)) {
				cnt++;
			}
		}
		
		double termFrequency = (double) cnt / words.size();
		return termFrequency;
	}
	
	public static DocumentData createDocumentData(List<String> words,List<String> terms) {
		DocumentData documentData = new DocumentData();
		
		for(String term: terms) {
			double termFrequency = calculateTermFrequency(words, term);
			documentData.putTermFrequency(term, termFrequency);
		}
		return documentData;
	}
	
	public static Map<Double, List<String>> getDocumentsScores(List<String> terms,
			Map<String, DocumentData> documentResults) {
		TreeMap<Double, List<String>> scoreToDoc = new TreeMap<>();
		
		Map<String, Double> termToInverseDocumentFrequency = getTermToInverseDocumentFrequencyMap(terms, documentResults);
		
		for (String document : documentResults.keySet()) {
			DocumentData documentData = documentResults.get(document);
			
			double score = calculateDocumentScore(terms, documentData, termToInverseDocumentFrequency);
			
			addDocumentScoreToTreeMap(scoreToDoc, score, document);
		}
		return scoreToDoc.descendingMap();
	}
	
	private static void addDocumentScoreToTreeMap(TreeMap<Double, List<String>> scoreToDoc, double score, String document) {
		List<String> booksWithCurrentScore = scoreToDoc.get(score);
		if (booksWithCurrentScore == null) {
			booksWithCurrentScore = new ArrayList<>();
		}
		booksWithCurrentScore.add(document);
		scoreToDoc.put(score, booksWithCurrentScore);
	}
	
	private static double calculateDocumentScore(List<String> terms,
			DocumentData documentData,
			Map<String, Double> termToInverseDocumentFrequency) {
		double score = 0;
		for (String term : terms) {
			double termFrequency = documentData.getTermFrequency(term);
			double inverseTermFrequency = termToInverseDocumentFrequency.get(term);
			score += termFrequency * inverseTermFrequency;
		}
		return score;
	}
	
	public static double getInverseDocumentFrequency(String term, Map<String,DocumentData> documentResults) {
		double nt = 0;
		
		for(String document: documentResults.keySet()) {
			DocumentData documentData = documentResults.get(document);
			double termFrequency = documentData.getTermFrequency(term);
			if(termFrequency > 0) nt++;
		}
		
		return nt == 0 ? 0 : Math.log10((double) documentResults.size() / nt);
	}
	
	private static Map<String, Double> getTermToInverseDocumentFrequencyMap(List<String> terms,
			Map<String, DocumentData> documentResults) {
		Map<String, Double> termToIDF = new HashMap<>();
		for (String term : terms) {
			double idf = getInverseDocumentFrequency(term, documentResults);
			termToIDF.put(term, idf);
		}
		return termToIDF;
	}
	
	public static List<String> getWordsFromDocument(List<String> lines) {
		List<String> words = new ArrayList<>();
		for (String line : lines) {
			words.addAll(getWordsFromLine(line));
		}
		return words;
	}
	
	public static List<String> getWordsFromLine(String line) {
		if (line == null || line.trim().isEmpty()) {
			return new ArrayList<>();
		}
		String[] split = line.split("(\\.)+|(,)+|( )+|(-)+|(\\?)+|(!)+|(;)+|(:)+|(/d)+|(/n)+");
		List<String> words = new ArrayList<>();
		for (String s : split) {
			if (!s.isEmpty()) {
				words.add(s);
			}
		}
		return words;
	}
}
