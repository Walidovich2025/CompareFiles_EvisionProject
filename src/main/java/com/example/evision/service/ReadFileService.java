package com.example.evision.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.evision.exception.FileProcessingException;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ReadFileService {

    private static final Pattern ALPHABETIC_WORD_PATTERN = Pattern.compile("\\b[a-zA-Z]+\\b");
    private static final int OPTIMAL_BUFFER_SIZE = 32768; // Increased for better performance with large files
    private static final int MAX_TEXT_SEGMENT_SIZE = 65536; // Limit segment size to prevent memory issues
    
    public Map<String, Integer> getFreqOfWords(Path filePath, int bufferSize) {
        Map<String, Integer> freqOfWordsMap = new HashMap<>();
        
        try (BufferedReader fileReader = Files.newBufferedReader(filePath)) {
            char[] readBuffer = new char[Math.max(bufferSize, OPTIMAL_BUFFER_SIZE)];
            StringBuilder textAccumulator = new StringBuilder();
            int charasRead;
            long totalWordsProcessed = 0;
            
            while ((charasRead = fileReader.read(readBuffer)) != -1) {
                textAccumulator.append(readBuffer, 0, charasRead);
                
                // manage memory efficiently
                if (textAccumulator.length() > MAX_TEXT_SEGMENT_SIZE) {
                    totalWordsProcessed += processTextSegment(textAccumulator, freqOfWordsMap);
                }
            }
            
            // Process remaining text
            if (textAccumulator.length() > 0) {
                totalWordsProcessed += processTextSegment(textAccumulator, freqOfWordsMap);
            }
            
            log.debug("Processed {} words from file: {}", totalWordsProcessed, filePath.getFileName());
            
        } catch (IOException e) {
            throw new FileProcessingException("Failed to process file: " + filePath.getFileName(), e);
        }
        
        return freqOfWordsMap;//now i catch each word with its freq
    }

    private int processTextSegment(StringBuilder textAccumulator, Map<String, Integer> freqOfWordsMap) {
        String currentText = textAccumulator.toString();
        Matcher wordMatcher = ALPHABETIC_WORD_PATTERN.matcher(currentText);
        int availabeWords = 0;
        
        while (wordMatcher.find()) {
            String extractedWord = wordMatcher.group().toLowerCase();
            freqOfWordsMap.merge(extractedWord, 1, Integer::sum);
            availabeWords++;
        }
        
        // Keep only unavailable text for next segment
        int lastAvailablePosition = findLastAvailablePosition(currentText);
        if (lastAvailablePosition < textAccumulator.length()) {
            textAccumulator.delete(0, lastAvailablePosition);
        } else {
            textAccumulator.setLength(0);
        }
        
        return availabeWords;
    }


    //evey part of text is word if it is alphabetic
     private int findLastAvailablePosition(String text) {
        for (int i = text.length() - 1; i >= 0; i--) {
            if (!Character.isAlphabetic(text.charAt(i))) {
                return i + 1;
            }
        }
        return 0;
    }



}
