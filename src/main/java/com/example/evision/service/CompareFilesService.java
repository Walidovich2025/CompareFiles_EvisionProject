package com.example.evision.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.Comparator;


import org.springframework.stereotype.Service;

import com.example.evision.config.comoreFilesConfig;
import com.example.evision.dto.SimilarFilesDTO;
import com.example.evision.exception.FileProcessingException;
import com.example.evision.util.FileValidation;

import lombok.RequiredArgsConstructor;



import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompareFilesService {


     private final comoreFilesConfig configSettings;
    private final ReadFileService readFileService;
    private final CalculateSimliarityService calculateSimliarityService;
    
    public List<SimilarFilesDTO> compareFiles() {
        if (configSettings.getSourceFile() == null || configSettings.getSourceFile().getPath() == null) {
            throw new FileProcessingException("Reference file path is not found");
        }
        if (configSettings.getPoolDirectory() == null || configSettings.getPoolDirectory().getPath() == null) {
            throw new FileProcessingException("Target directory path is not found");
        }
        
        Path referenceFilePath = Paths.get(configSettings.getSourceFile().getPath());
        Path targetDirectoryPath = Paths.get(configSettings.getPoolDirectory().getPath());
        
        validatePaths(referenceFilePath, targetDirectoryPath);
        
        log.info("Starting comparison process for reference file: {}", referenceFilePath.getFileName());
        
        // Process reference file first
        Map<String, Integer> referenceWordMap = readFileService.getFreqOfWords(
            referenceFilePath, configSettings.getWordBufferSize());
        
        log.info("Processed reference file: {} unique words found", referenceWordMap.size());
        
        // Get candidate files
        List<Path> candidateFiles = getCandidateFiles(targetDirectoryPath);
        log.info("Found {} candidate files in target directory", candidateFiles.size());
        
        if (candidateFiles.size() > 20) {
            log.warn("Found {} files, which exceeds the recommended limit of 20 files", candidateFiles.size());
        }
        
        return processCandidateFiles(candidateFiles, referenceWordMap);
    }
    
    public SimilarFilesDTO findMostSimilarFile() {
        List<SimilarFilesDTO> comparisonResults = compareFiles();
        return comparisonResults.stream()
                .max(Comparator.comparingDouble(SimilarFilesDTO::getSimilarityScore))
                .orElseThrow(() -> new FileProcessingException("No files found for comparison"));
    }
    
    private List<SimilarFilesDTO> processCandidateFiles(List<Path> candidateFiles, Map<String, Integer> referenceWordMap) {
        long startTime = System.currentTimeMillis();
        
        Stream<Path> fileStream = configSettings.getParallelProcessing().isEnabled() ? 
                candidateFiles.parallelStream() : candidateFiles.stream();
        
        List<SimilarFilesDTO> results = fileStream
                .map(candidateFile -> processSingleCandidateFile(candidateFile, referenceWordMap))
                .sorted((result1, result2) -> Double.compare(result2.getSimilarityScore(), result1.getSimilarityScore()))
                .collect(Collectors.toList());   
        
        long processingTime = System.currentTimeMillis() - startTime;
        log.info("Completed comparison of {} files in {} ms", candidateFiles.size(), processingTime);
        
        return results;
    }
    
    private SimilarFilesDTO processSingleCandidateFile(Path candidateFile, Map<String, Integer> referenceWordMap) {
        long fileStartTime = System.currentTimeMillis();
        
        try {
            log.debug("Processing candidate file: {}", candidateFile.getFileName());
            
            Map<String, Integer> candidateWordMap = readFileService.getFreqOfWords(
                candidateFile, configSettings.getWordBufferSize());
            
            var similarityData = calculateSimliarityService.calculateSimilarity(referenceWordMap, candidateWordMap);
            
            long fileProcessingTime = System.currentTimeMillis() - fileStartTime;
            log.debug("Processed {} in {} ms - Score: {:.2f}%", 
                candidateFile.getFileName(), fileProcessingTime, similarityData.score());
            
            return new SimilarFilesDTO(
                candidateFile.getFileName().toString(),
                similarityData.score(),
                candidateWordMap.values().stream().mapToInt(Integer::intValue).sum(),
                similarityData.matchingWords(),
                similarityData.totalUniqueWords()
            );
            
        } catch (Exception e) {
            log.error("Error processing candidate file: {}", candidateFile.getFileName(), e);
            return new SimilarFilesDTO(
                candidateFile.getFileName().toString(),
                0.0,
                0,
                0,
                referenceWordMap.size()
            );
        }
    }
    
    private void validatePaths(Path referenceFilePath, Path targetDirectoryPath) {
        FileValidation.validateSourceFile(referenceFilePath);
        FileValidation.validatePoolDirectory(targetDirectoryPath);
    }
    
    private List<Path> getCandidateFiles(Path directoryPath) {
        try (Stream<Path> paths = Files.list(directoryPath)) {
            return paths.filter(Files::isRegularFile)
                       .filter(Files::isReadable)
                       .collect(Collectors.toList());
        } catch (IOException e) {
            throw new FileProcessingException("Failed to list files in target directory", e);
        }
    }
}


