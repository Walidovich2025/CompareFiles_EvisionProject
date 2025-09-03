package com.example.evision.service;

import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

@Service
public class CalculateSimliarityService {


   public SimilarityResult calculateSimilarity(Map<String, Integer> referenceWordMap, Map<String, Integer> candidateWordMap) {
        if (referenceWordMap.isEmpty() && candidateWordMap.isEmpty()) {
            return new SimilarityResult(100.0, 0, 0);
        }
        if (referenceWordMap.isEmpty() || candidateWordMap.isEmpty()) {
            return new SimilarityResult(0.0, 0, referenceWordMap.size() + candidateWordMap.size());
        }
        
        Set<String> referenceWords = referenceWordMap.keySet();//insertion fre for comapre with candicte to calc simalirty "fileA"
        Set<String> candidateWords = candidateWordMap.keySet();//union freq for compare with reference
        
        // Count matching words (words that exist in both files)
        int matchingWordsCount = (int) referenceWords.stream()
                .filter(candidateWords::contains)
                .count();
        
        // Calculate similarity based on the requirements:100% || 0% || percentage
       
        if (matchingWordsCount == 0) {
            // No matching
            return new SimilarityResult(0.0, 0, referenceWords.size());
        } else if (matchingWordsCount == referenceWords.size() && referenceWords.size() == candidateWords.size()) {
            // Perfect match: 
            return new SimilarityResult(100.0, matchingWordsCount, referenceWords.size());
        } else {
            // Partial match:
            double PartialPercentagesimilarity = (matchingWordsCount / (double) referenceWords.size()) * 100.0;
            return new SimilarityResult(PartialPercentagesimilarity, matchingWordsCount, referenceWords.size());
        }
    }
    
    public record SimilarityResult(double score, int matchingWords, int totalUniqueWords) {}

}
