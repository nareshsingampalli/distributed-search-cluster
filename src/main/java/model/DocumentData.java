package model;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

public class DocumentData implements Serializable{
	private Map<String, Double> termToFrequency = new HashMap<>();
	public void putTermFrequency(String word, double frequency) {
		termToFrequency.put(word, frequency);
	}
	
	public double getTermFrequency(String term) {
		return termToFrequency.getOrDefault(term, 0.0);
	}
	
	
}
