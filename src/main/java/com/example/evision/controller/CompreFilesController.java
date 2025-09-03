package com.example.evision.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.evision.dto.SimilarFilesDTO;
import com.example.evision.exception.FileProcessingException;
import com.example.evision.service.CompareFilesService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/v1/file-comparison")
@RequiredArgsConstructor
@Slf4j
public class CompreFilesController {

    private final CompareFilesService compareFilesService;
    
    @GetMapping("/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("Text Comparison Service is running");
    }
    
    @GetMapping("/compare")
    public ResponseEntity<List<SimilarFilesDTO>> compareAllFiles() {
        try {
            log.info("Starting file comparison process");
            List<SimilarFilesDTO> comparisonResults = compareFilesService.compareFiles();
            log.info("File comparison completed successfully. Found {} results", comparisonResults.size());
            return ResponseEntity.ok(comparisonResults);
        } catch (FileProcessingException e) {
            log.error("File processing error: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Unexpected error during file comparison: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    @GetMapping("/most-similar")
    public ResponseEntity<SimilarFilesDTO> getMostSimilarFile() {
        try {
            log.info("Finding most similar file");
            SimilarFilesDTO bestMatch = compareFilesService.findMostSimilarFile();
            log.info("Most similar file found: {} with score: {}", bestMatch.getFileName(), bestMatch.getSimilarityScore());
            return ResponseEntity.ok(bestMatch);
        } catch (FileProcessingException e) {
            log.error("File processing error: {}", e.getMessage(), e);
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("Unexpected error finding most similar file: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().build();
        }
    }

}
