package com.example.filedownload.service;

import com.example.filedownload.model.DataRecord;
import com.example.filedownload.repository.DataRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.Writer;
import java.util.List;
import java.util.stream.Stream;

@Service
public class DataExportService {

    private final DataRecordRepository repository;

    public DataExportService(DataRecordRepository repository) {
        this.repository = repository;
    }

    public void writeAllSync(Writer writer) throws IOException {
        int pageSize = 10000;
        long page = 0;
        List<DataRecord> batch;
        do {
            batch = repository.findAll(org.springframework.data.domain.PageRequest.of((int) page, pageSize)).getContent();
            for (DataRecord record : batch) {
                writer.write(formatRecord(record));
            }
            writer.flush();
            page++;
        } while (!batch.isEmpty());
    }

    @Transactional(readOnly = true)
    public void writeAllStreamed(Writer writer) throws IOException {
        try (Stream<DataRecord> stream = repository.streamAllByOrderById()) {
            stream.forEach(record -> {
                try {
                    writer.write(formatRecord(record));
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
        writer.flush();
    }

    private String formatRecord(DataRecord record) {
        StringBuilder sb = new StringBuilder();
        sb.append(record.getId()).append(',');
        sb.append(escape(record.getName())).append(',');
        sb.append(escape(record.getContent())).append('\n');
        return sb.toString();
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\n")) {
            return '"' + escaped + '"';
        }
        return escaped;
    }
}
