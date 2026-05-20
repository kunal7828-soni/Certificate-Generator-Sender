package com.certifyflow.services;

import com.certifyflow.certificate.CertificateGenerator;
import com.certifyflow.email.EmailSenderService;
import com.certifyflow.models.TextPlacement;
import javafx.concurrent.Task;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Handles bulk generation and sending using background threads to keep UI responsive.
 */
public class BatchProcessingService {

    private final CertificateGenerator certificateGenerator;
    private final EmailSenderService emailSenderService;

    public BatchProcessingService(CertificateGenerator generator, EmailSenderService emailSender) {
        this.certificateGenerator = generator;
        this.emailSenderService = emailSender;
    }

    /**
     * Creates a JavaFX Task that processes the batch in the background.
     * Use Thread or ExecutorService to run this task.
     */
    public Task<Void> createBatchTask(
            List<Map<String, String>> dataList, 
            File templateFile, 
            List<TextPlacement> placements,
            File outputDir,
            String emailColumn,
            String subjectTemplate,
            String bodyTemplate
    ) {
        return new Task<>() {
            @Override
            protected Void call() throws Exception {
                int total = dataList.size();
                AtomicInteger successCount = new AtomicInteger(0);
                AtomicInteger failCount = new AtomicInteger(0);
                
                // Using a thread pool for parallel generation
                int threads = Runtime.getRuntime().availableProcessors();
                ExecutorService executor = Executors.newFixedThreadPool(threads);

                for (int i = 0; i < total; i++) {
                    final int index = i;
                    final Map<String, String> rowData = dataList.get(i);
                    
                    executor.submit(() -> {
                        try {
                            String email = rowData.get(emailColumn);
                            String extension = "png";
                            if (templateFile.getName().toLowerCase().endsWith(".jpg") || templateFile.getName().toLowerCase().endsWith(".jpeg")) {
                                extension = "jpg";
                            }
                            String fileName = "Certificate_" + System.currentTimeMillis() + "_" + index + "." + extension;
                            File outputFile = new File(outputDir, fileName);

                            // 1. Generate Certificate
                            certificateGenerator.generateCertificate(templateFile, outputFile, rowData, placements, extension);
                            
                            // 2. Send Email (Optional)
                            if (emailSenderService != null && email != null && !email.isEmpty()) {
                                String body = substitutePlaceholders(bodyTemplate, rowData);
                                String subject = substitutePlaceholders(subjectTemplate, rowData);
                                emailSenderService.sendEmail(email, subject, body, outputFile);
                            }

                            successCount.incrementAndGet();
                        } catch (Exception e) {
                            System.err.println("Failed on row " + index + ": " + e.getMessage());
                            failCount.incrementAndGet();
                        } finally {
                            updateProgress(successCount.get() + failCount.get(), total);
                            updateMessage("Processed " + (successCount.get() + failCount.get()) + " of " + total);
                        }
                    });
                }

                executor.shutdown();
                executor.awaitTermination(1, TimeUnit.HOURS);
                
                // Save to DB history here
                // e.g., String query = "INSERT INTO history (batch_name, success_count, fail_count) VALUES ('Batch', " + successCount.get() + ", " + failCount.get() + ")";
                
                return null;
            }
        };
    }

    private String substitutePlaceholders(String template, Map<String, String> data) {
        if (template == null) return "";
        String result = template;
        for (Map.Entry<String, String> entry : data.entrySet()) {
            String placeholder = "[" + entry.getKey() + "]";
            if (result.contains(placeholder)) {
                result = result.replace(placeholder, entry.getValue());
            }
        }
        return result;
    }
}
