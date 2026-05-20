<<<<<<< HEAD
# CertifyFlow AI

CertifyFlow AI is a production-ready, AI-Powered Certificate Generation and Email Sender software built with Java 17 and JavaFX.

## Features
- **Modern UI**: Clean, professional UI with Dark/Light mode support.
- **Excel Reader**: Dynamic parsing of .xlsx files using Apache POI.
- **Certificate Engine**: High-performance text rendering with auto-scaling font sizes via Java 2D.
- **AI/OCR System**: Uses Tesseract OCR to automatically detect and suggest text zones on empty templates.
- **Email Sender**: Bulk SMTP emailing with automatic PDF/PNG attachments via JavaMail.
- **SQLite Database**: Persistent storage of configurations, templates, and history logs.
- **Performance Optimized**: Multi-threaded generation and sending using ExecutorService.

## Project Structure
```text
src/
 ├── main/
 │   ├── java/com/certifyflow/
 │   │   ├── ai/               # OCRDetectionService
 │   │   ├── certificate/      # CertificateGenerator
 │   │   ├── config/           # ThemeManager
 │   │   ├── database/         # SQLiteManager
 │   │   ├── email/            # EmailSenderService
 │   │   ├── excel/            # ExcelReaderService
 │   │   ├── models/           # TextPlacement
 │   │   ├── services/         # AnalyticsService, BatchProcessingService
 │   │   ├── ui/               # DashboardController
 │   │   ├── utils/            # ExportUtils
 │   │   ├── AppLauncher.java  # Main execution class
 │   │   └── MainApp.java      # JavaFX Application class
 │   └── resources/
 │       ├── css/              # UI Styles
 │       └── fxml/             # UI Layouts
```

## Setup Instructions (IntelliJ IDEA)
1. **Open Project**: Select the root folder `CertificateSender` and open it in IntelliJ IDEA.
2. **JDK Setup**: Go to `File -> Project Structure -> Project` and ensure JDK 17 (or newer) is selected.
3. **Maven Import**: Ensure IntelliJ loads the `pom.xml` and downloads all dependencies.
4. **Run Application**: Locate `AppLauncher.java`, right-click and select **Run 'AppLauncher.main()'**.

> **Note on OCR (Tesseract):** 
> To use the AI text zone detection, ensure you have native Tesseract binaries installed or the `tessdata` folder placed appropriately on your system.

## Packaging into a Windows Installer (.exe)
Since the app uses JavaFX, the recommended way to bundle it is via the Maven Shade plugin and `jpackage` tool (included in JDK 14+).

1. **Build the Fat JAR**:
   Run the following Maven command to compile and build the shaded JAR:
   ```bash
   mvn clean package
   ```
   This produces `target/certifyflow-ai-1.0-SNAPSHOT.jar`.

2. **Run jpackage**:
   Use the `jpackage` utility to create a Windows installer:
   ```cmd
   jpackage --type exe --input target/ --name CertifyFlowAI --main-jar certifyflow-ai-1.0-SNAPSHOT.jar --main-class com.certifyflow.AppLauncher --win-shortcut --win-menu
   ```
   This will generate `CertifyFlowAI-1.0.exe` which can be installed like any professional desktop application.
=======
# Certificate-Generator-Sender
Certificate-Generator-Sender
>>>>>>> 5c751920dc39a82e135dc6030b0f167f9e880ce8
