package com.example.filedownload.web;

import com.example.filedownload.service.DataExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

@Controller
public class DownloadController {

    private final DataExportService dataExportService;

    public DownloadController(DataExportService dataExportService) {
        this.dataExportService = dataExportService;
    }

    @GetMapping("/")
    public String index() {
        return "forward:/index.html";
    }

    @GetMapping(path = "/download/sync", produces = "text/csv")
    public void downloadSync(HttpServletResponse response) throws IOException {
        System.out.println("[SYNC] Handling request on thread: " + Thread.currentThread().getName());
        response.setContentType("text/csv");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=sync-data.csv");

        Writer writer = response.getWriter();
        writer.write("id,name,content\n");
        dataExportService.writeAllSync(writer);
        writer.flush();
    }

    @GetMapping(path = "/download/async", produces = "text/csv")
    @ResponseBody
    public StreamingResponseBody downloadAsync(HttpServletResponse response) {
        System.out.println("[ASYNC-ENTRY] Handling request on thread: " + Thread.currentThread().getName());
        response.setContentType("text/csv");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=async-data.csv");

        return outputStream -> {
            System.out.println("[ASYNC-BODY] Streaming on thread: " + Thread.currentThread().getName());
            try (Writer writer = new OutputStreamWriter(outputStream, StandardCharsets.UTF_8)) {
                writer.write("id,name,content\n");
                dataExportService.writeAllStreamed(writer);
            }
        };
    }
}
