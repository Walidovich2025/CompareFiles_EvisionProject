package com.example.evision.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@Setter
@ToString
public class SimilarFilesDTO {



    private String fileName;
    private double similarityScore;
    private int wordCount;
    private int matchingWords;
    private int totalUniqueWords;


}
