package com.example.filedownload.config;

import com.example.filedownload.model.DataRecord;
import com.example.filedownload.repository.DataRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataInitializer {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    @Bean
    CommandLineRunner loadData(DataRecordRepository repository) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            int total = 10_000; // adjust as needed for "a lot" of data
            int batchSize = 1000;
            log.info("Seeding {} DataRecord rows...", total);

            for (int i = 0; i < total; i += batchSize) {
                List<DataRecord> batch = new ArrayList<>(batchSize);
                int upper = Math.min(i + batchSize, total);
                for (int j = i; j < upper; j++) {
                    String name = "Record-" + j;
                    String content = generateContent(j);
                    batch.add(new DataRecord(name, content));
                }
                repository.saveAll(batch);
            }
            log.info("Seeding completed");
        };
    }

    private String generateContent(int index) {
        String base = "This is a sample content line for record " + index + ". ";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10; i++) {
            sb.append(base);
        }
        return sb.toString();
    }
}
