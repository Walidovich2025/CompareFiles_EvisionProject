package com.example.evision.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@AllArgsConstructor
@ToString
public class SimilarFiles {

    private String fileName;
    private double similarityScore;
    private int wordCount;
    private int matchingWords;
    private int totalUniqueWords;

}
