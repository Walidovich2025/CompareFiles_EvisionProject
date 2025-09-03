package com.example.evision.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;


@Configuration
@ConfigurationProperties(prefix = "comparison")
@Getter
@Setter
public class comoreFilesConfig {


    private ReferenceFile sourceFile;
    private TargetDirectory poolDirectory;
    private ConcurrentProcessing parallelProcessing;
    private int batchSize = 1000;
    private int wordBufferSize = 8192;
    
    @Getter
    @Setter
    public static class ReferenceFile {
        private String path;
    }
    
    @Getter
    @Setter
    public static class TargetDirectory {
        private String path;
    }
    
    @Getter
    @Setter
    public static class ConcurrentProcessing {
        private boolean enabled = true;
    }

}
