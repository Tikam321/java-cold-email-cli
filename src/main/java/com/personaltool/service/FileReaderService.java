package com.personaltool.service;

import com.opencsv.bean.CsvToBean;
import com.opencsv.bean.CsvToBeanBuilder;
import com.personaltool.model.Recruiter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class FileReaderService {
    private static final Logger logger = LoggerFactory.getLogger(FileReaderService.class);

    public List<Recruiter> readRecruitersFromCsv(String filePath) {
        try {
            // Read all lines and filter out empty ones manually
            List<String> lines = Files.readAllLines(Paths.get(filePath), StandardCharsets.UTF_8);
            String cleanedCsv = lines.stream()
                    .filter(line -> line != null && !line.trim().isEmpty())
                    .collect(Collectors.joining("\n"));

            if (cleanedCsv.isEmpty()) {
                return Collections.emptyList();
            }

            try (StringReader reader = new StringReader(cleanedCsv)) {
                CsvToBean<Recruiter> csvToBean = new CsvToBeanBuilder<Recruiter>(reader)
                        .withType(Recruiter.class)
                        .withIgnoreLeadingWhiteSpace(true)
                        .build();

                return csvToBean.parse().stream()
                        .filter(r -> r.getEmail() != null && !r.getEmail().isBlank())
                        .collect(Collectors.toList());
            }
        } catch (IOException e) {
            logger.error("Error reading recruiters CSV file: {}", e.getMessage());
            return Collections.emptyList();
        } catch (Exception e) {
            logger.error("Error parsing recruiters CSV: {}", e.getMessage());
            return Collections.emptyList();
        }
    }

    public String readTemplate(String filePath) {
        try {
            return Files.readString(Paths.get(filePath), StandardCharsets.UTF_8);
        } catch (IOException e) {
            logger.error("Error reading template file: {}", e.getMessage());
            return "";
        }
    }
}
