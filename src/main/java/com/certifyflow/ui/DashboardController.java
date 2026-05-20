package com.certifyflow.ui;

import com.certifyflow.config.ThemeManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.input.DragEvent;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.VBox;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;

import com.certifyflow.excel.ExcelReaderService;
import com.certifyflow.certificate.CertificateGenerator;
import com.certifyflow.email.EmailSenderService;
import com.certifyflow.services.BatchProcessingService;
import com.certifyflow.models.TextPlacement;
import com.certifyflow.database.SQLiteManager;

import javafx.concurrent.Task;
import javafx.scene.image.Image;

public class DashboardController {

    @FXML private Button btnTemplates;
    @FXML private Button btnData;
    @FXML private Button btnEmailTemplate;
    @FXML private Button btnSend;
    @FXML private Button btnSettings;
    
    @FXML private VBox viewTemplates;
    @FXML private VBox viewData;
    @FXML private VBox viewEmailTemplate;
    @FXML private VBox viewSend;
    @FXML private VBox viewSettings;
    
    @FXML private javafx.scene.control.Label lblExcelStatus;
    @FXML private javafx.scene.control.Label lblProgressStatus;
    @FXML private javafx.scene.control.ProgressBar progressBar;
    
    @FXML private javafx.scene.control.Label lblTemplateStatus;
    @FXML private javafx.scene.image.ImageView templatePreview;
    
    @FXML private javafx.scene.layout.Pane drawingPane;
    @FXML private javafx.scene.control.Label lblPlacementsCount;
    @FXML private javafx.scene.image.ImageView finalPreview;
    @FXML private Button btnApproveSend;
    
    @FXML private javafx.scene.control.TextField txtSmtpHost;
    @FXML private javafx.scene.control.TextField txtSmtpPort;
    @FXML private javafx.scene.control.TextField txtSmtpUser;
    @FXML private javafx.scene.control.PasswordField txtSmtpPass;
    @FXML private javafx.scene.control.Label lblSettingsStatus;

    @FXML private javafx.scene.control.TextField txtEmailSubject;
    @FXML private javafx.scene.control.TextArea txtEmailBody;

    private File currentTemplateFile;
    private File currentExcelFile;
    private List<Map<String, String>> excelDataCache;
    
    // Visual Mapping state
    private double startX, startY;
    private javafx.scene.shape.Rectangle currentRect;
    private List<TextPlacement> userPlacements = new ArrayList<>();

    @FXML
    public void initialize() {
        loadSettings();
        handleNavTemplates();
    }
    
    private void loadSettings() {
        Connection conn = SQLiteManager.getConnection();
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT key, value FROM settings");
            while (rs.next()) {
                String key = rs.getString("key");
                String value = rs.getString("value");
                if ("smtpHost".equals(key)) txtSmtpHost.setText(value);
                if ("smtpPort".equals(key)) txtSmtpPort.setText(value);
                if ("smtpUser".equals(key)) txtSmtpUser.setText(value);
                if ("smtpPass".equals(key)) txtSmtpPass.setText(value);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleSaveSettings() {
        Connection conn = SQLiteManager.getConnection();
        try (Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("INSERT OR REPLACE INTO settings (key, value) VALUES ('smtpHost', '" + txtSmtpHost.getText() + "')");
            stmt.executeUpdate("INSERT OR REPLACE INTO settings (key, value) VALUES ('smtpPort', '" + txtSmtpPort.getText() + "')");
            stmt.executeUpdate("INSERT OR REPLACE INTO settings (key, value) VALUES ('smtpUser', '" + txtSmtpUser.getText() + "')");
            stmt.executeUpdate("INSERT OR REPLACE INTO settings (key, value) VALUES ('smtpPass', '" + txtSmtpPass.getText() + "')");
            lblSettingsStatus.setText("Settings saved successfully.");
        } catch (Exception e) {
            lblSettingsStatus.setText("Failed to save settings: " + e.getMessage());
        }
    }

    @FXML
    private void handleNavTemplates() {
        setActiveButton(btnTemplates);
        showView(viewTemplates);
    }

    @FXML
    private void handleNavData() {
        setActiveButton(btnData);
        showView(viewData);
    }

    @FXML
    private void handleNavEmailTemplate() {
        setActiveButton(btnEmailTemplate);
        showView(viewEmailTemplate);
    }

    @FXML
    private void handleNavSend() {
        setActiveButton(btnSend);
        showView(viewSend);
    }

    @FXML
    private void handleNavSettings() {
        setActiveButton(btnSettings);
        showView(viewSettings);
    }

    @FXML
    private void handleDragOver(DragEvent event) {
        if (event.getDragboard().hasFiles()) {
            event.acceptTransferModes(TransferMode.COPY);
        }
        event.consume();
    }

    @FXML
    private void handleTemplateDrop(DragEvent event) {
        List<File> files = event.getDragboard().getFiles();
        if (!files.isEmpty()) {
            currentTemplateFile = files.get(0);
            lblTemplateStatus.setText("Loaded: " + currentTemplateFile.getName());
            Image image = new Image(currentTemplateFile.toURI().toString());
            templatePreview.setImage(image);
            drawingPane.setPrefSize(templatePreview.getBoundsInParent().getWidth(), templatePreview.getBoundsInParent().getHeight());
            System.out.println("Template loaded: " + currentTemplateFile.getAbsolutePath());
        }
        event.setDropCompleted(true);
        event.consume();
    }

    @FXML
    private void handleExcelDrop(DragEvent event) {
        List<File> files = event.getDragboard().getFiles();
        if (!files.isEmpty() && files.get(0).getName().endsWith(".xlsx")) {
            currentExcelFile = files.get(0);
            lblExcelStatus.setText("Loaded: " + currentExcelFile.getName());
            excelDataCache = null; // reset cache
            System.out.println("Excel loaded: " + currentExcelFile.getAbsolutePath());
        }
        event.setDropCompleted(true);
        event.consume();
    }
    
    // Visual Mapping Handlers
    @FXML
    private void handleMousePressed(javafx.scene.input.MouseEvent event) {
        if (currentTemplateFile == null) return;
        startX = event.getX();
        startY = event.getY();
        currentRect = new javafx.scene.shape.Rectangle(startX, startY, 0, 0);
        currentRect.setStroke(javafx.scene.paint.Color.BLUE);
        currentRect.setFill(javafx.scene.paint.Color.rgb(0, 0, 255, 0.2));
        drawingPane.getChildren().add(currentRect);
    }

    @FXML
    private void handleMouseDragged(javafx.scene.input.MouseEvent event) {
        if (currentRect == null) return;
        double currentX = event.getX();
        double currentY = event.getY();
        
        double x = Math.min(startX, currentX);
        double y = Math.min(startY, currentY);
        double width = Math.abs(currentX - startX);
        double height = Math.abs(currentY - startY);
        
        currentRect.setX(x);
        currentRect.setY(y);
        currentRect.setWidth(width);
        currentRect.setHeight(height);
    }

    @FXML
    private void handleMouseReleased(javafx.scene.input.MouseEvent event) {
        if (currentRect == null || currentRect.getWidth() < 10 || currentRect.getHeight() < 10) {
            if (currentRect != null) drawingPane.getChildren().remove(currentRect);
            return;
        }
        
        javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
        dialog.setTitle("Map Field");
        dialog.setHeaderText("Enter Column Name (e.g. NAME, BRANCH).");
        dialog.setContentText("Column Name:");
        
        java.util.Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.get().trim().isEmpty()) {
            String colName = result.get().trim();
            
            // Scale ratio to map screen pixels to actual image pixels
            double imageActualWidth = templatePreview.getImage().getWidth();
            double imageActualHeight = templatePreview.getImage().getHeight();
            double imageViewWidth = templatePreview.getBoundsInParent().getWidth();
            double scaleRatio = imageActualWidth / imageViewWidth;
            
            int realX = (int) (currentRect.getX() * scaleRatio);
            int realY = (int) ((currentRect.getY() + currentRect.getHeight() * 0.8) * scaleRatio); // Approximate baseline
            int realWidth = (int) (currentRect.getWidth() * scaleRatio);
            int realHeight = (int) (currentRect.getHeight() * scaleRatio);
            
            // The font size will exactly match the height of the box drawn by the user!
            userPlacements.add(new TextPlacement(colName, realX, realY, realWidth, realHeight, "Arial", java.awt.Color.BLACK, "CENTER"));
            
            javafx.scene.control.Label lbl = new javafx.scene.control.Label(colName);
            lbl.setLayoutX(currentRect.getX() + 5);
            lbl.setLayoutY(currentRect.getY() + 5);
            lbl.setStyle("-fx-text-fill: black; -fx-font-weight: bold; -fx-background-color: rgba(255,255,255,0.7);");
            drawingPane.getChildren().add(lbl);
            
            lblPlacementsCount.setText(userPlacements.size() + " mapped fields.");
        } else {
            drawingPane.getChildren().remove(currentRect);
        }
        currentRect = null;
    }
    
    @FXML
    private void handleClearPlacements() {
        drawingPane.getChildren().clear();
        userPlacements.clear();
        lblPlacementsCount.setText("0 mapped fields.");
    }
    
    @FXML
    private void handleGeneratePreviews() {
        if (currentTemplateFile == null || currentExcelFile == null || userPlacements.isEmpty()) {
            lblProgressStatus.setText("Error: Load template, Excel, and map at least 1 field.");
            return;
        }
        
        lblProgressStatus.setText("Generating preview...");
        try {
            if (excelDataCache == null) {
                ExcelReaderService reader = new ExcelReaderService();
                excelDataCache = reader.readExcelFile(currentExcelFile);
            }
            if (excelDataCache.isEmpty()) return;
            
            File outputDir = new File("output");
            if (!outputDir.exists()) outputDir.mkdir();
            
            String extension = "png";
            if (currentTemplateFile.getName().toLowerCase().endsWith(".jpg") || currentTemplateFile.getName().toLowerCase().endsWith(".jpeg")) {
                extension = "jpg";
            }
            
            CertificateGenerator certGen = new CertificateGenerator();
            File previewFile = new File(outputDir, "Preview." + extension);
            
            // Just generate one for preview
            certGen.generateCertificate(currentTemplateFile, previewFile, excelDataCache.get(0), userPlacements, extension);
            
            // Force refresh of image by appending time query to URL
            finalPreview.setImage(new Image(previewFile.toURI().toString() + "?time=" + System.currentTimeMillis()));
            lblProgressStatus.setText("Preview generated! Please review it above.");
            btnApproveSend.setDisable(false);
            
        } catch (Exception e) {
            e.printStackTrace();
            lblProgressStatus.setText("Error: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleStartProcessing() {
        if (currentTemplateFile == null || excelDataCache == null || userPlacements.isEmpty()) {
            lblProgressStatus.setText("Error: Generate previews first before sending.");
            return;
        }
        
        lblProgressStatus.setText("Starting background processing for " + excelDataCache.size() + " records...");
        progressBar.setProgress(0.0);
        
        try {
            // Find an email column to use
            String emailColumn = "";
            for (String key : excelDataCache.get(0).keySet()) {
                if (key.toUpperCase().contains("MAIL")) emailColumn = key;
            }
            
            File outputDir = new File("output");
            if (!outputDir.exists()) outputDir.mkdir();
            
            CertificateGenerator certGen = new CertificateGenerator();
            
            EmailSenderService emailSender = null;
            if (!txtSmtpHost.getText().trim().isEmpty() && !txtSmtpUser.getText().trim().isEmpty()) {
                emailSender = new EmailSenderService(
                        txtSmtpHost.getText(), txtSmtpPort.getText(), 
                        txtSmtpUser.getText(), txtSmtpPass.getText()
                );
            }
            
            BatchProcessingService batchService = new BatchProcessingService(certGen, emailSender);
            
            String subject = txtEmailSubject.getText();
            if (subject == null || subject.trim().isEmpty()) {
                subject = "Your Certificate";
            }
            String body = txtEmailBody.getText();
            if (body == null || body.trim().isEmpty()) {
                body = "Hello,\n\nAttached is your certificate.";
            }
            
            Task<Void> task = batchService.createBatchTask(
                    excelDataCache, currentTemplateFile, userPlacements, outputDir, 
                    emailColumn, subject, body
            );
            
            progressBar.progressProperty().bind(task.progressProperty());
            task.messageProperty().addListener((obs, oldMsg, newMsg) -> {
                lblProgressStatus.setText(newMsg);
            });
            
            task.setOnSucceeded(e -> {
                progressBar.progressProperty().unbind();
                progressBar.setProgress(1.0);
                lblProgressStatus.setText("Processing completed successfully. Saved to 'output' folder.");
                btnApproveSend.setDisable(true); // reset
            });
            
            task.setOnFailed(e -> {
                progressBar.progressProperty().unbind();
                lblProgressStatus.setText("Processing failed.");
                task.getException().printStackTrace();
            });
            
            new Thread(task).start();
            
        } catch (Exception e) {
            lblProgressStatus.setText("Error starting process: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void setActiveButton(Button activeBtn) {
        btnTemplates.getStyleClass().remove("active");
        btnData.getStyleClass().remove("active");
        btnEmailTemplate.getStyleClass().remove("active");
        btnSend.getStyleClass().remove("active");
        btnSettings.getStyleClass().remove("active");
        
        activeBtn.getStyleClass().add("active");
    }

    private void showView(VBox activeView) {
        viewTemplates.setVisible(false);
        viewData.setVisible(false);
        viewEmailTemplate.setVisible(false);
        viewSend.setVisible(false);
        viewSettings.setVisible(false);
        
        viewTemplates.setManaged(false);
        viewData.setManaged(false);
        viewEmailTemplate.setManaged(false);
        viewSend.setManaged(false);
        viewSettings.setManaged(false);
        
        activeView.setVisible(true);
        activeView.setManaged(true);
    }
}
