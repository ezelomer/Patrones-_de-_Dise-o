/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package perincipal;
    import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
/**
 *
 * @author jhonn
 */
public class DocFlowEngine {
  
    public static void main(String[] args) {
        // Crear procesador
        DocumentProcessor processor = new DocumentProcessor();
        
        // Registrar observadores
        processor.registerObserver(new EmailNotifier());
        processor.registerObserver(new SlackNotifier());
        // Pueden añadirse más observadores fácilmente
        
        // Crear trabajo de procesamiento
        User premiumUser = new User("juan.perez", "Premium");
        DocumentJob job = new DocumentJob(
            "/ruta/al/documento.docx", 
            "PDF", 
            "Confidencial", 
            true, 
            premiumUser
        );
        
        // Procesar documento
        processor.processDocument(job);
    }
}
    
}


    static class DocumentProcessor {

        public DocumentProcessor() {
        }
    }
  

// ---- Interfaces del Patrón Observer ----
interface DocumentProcessingObserver {
    void update(DocumentProcessingEvent event);
}

interface DocumentProcessingSubject {
    void registerObserver(DocumentProcessingObserver observer);
    void removeObserver(DocumentProcessingObserver observer);
    void notifyObservers(DocumentProcessingEvent event);
}

// ---- Evento para notificaciones ----
class DocumentProcessingEvent {
    private DocumentJob job;
    private String eventType; // "VALIDATION_SUCCESS", "CONVERSION_COMPLETE", "ERROR", etc.
    private String message;
    private byte[] convertedFile;
    
    public DocumentProcessingEvent(DocumentJob job, String eventType, String message) {
        this.job = job;
        this.eventType = eventType;
        this.message = message;
    }
    
    public DocumentProcessingEvent(DocumentJob job, String eventType, String message, byte[] convertedFile) {
        this(job, eventType, message);
        this.convertedFile = convertedFile;
    }
    
    // Getters
    public DocumentJob getJob() { return job; }
    public String getEventType() { return eventType; }
    public String getMessage() { return message; }
    public byte[] getConvertedFile() { return convertedFile; }
}

// ---- Clases de Soporte ----
class DocumentJob {
    private String sourceFilePath;
    private String outputFormat; // "PDF", "DOCX", "TXT"
    private String watermarkText;
    private boolean highPriority;
    private String userEmail;
    private User requestingUser;
    
    public DocumentJob(String source, String format, String watermark, boolean priority, User user) {
        this.sourceFilePath = source;
        this.outputFormat = format;
        this.watermarkText = watermark;
        this.highPriority = priority;
        this.requestingUser = user;
        this.userEmail = user != null ? user.getUsername() + "@example.com" : "";
    }
    
    // Getters
    public String getSourceFilePath() { return sourceFilePath; }
    public String getOutputFormat() { return outputFormat; }
    public String getWatermarkText() { return watermarkText; }
    public boolean isHighPriority() { return highPriority; }
    public String getUserEmail() { return userEmail; }
    public User getRequestingUser() { return requestingUser; }
}

class User {
    private String username;
    private String plan; // "Free", "Premium"
    
    public User(String username, String plan) {
        this.username = username;
        this.plan = plan;
    }
    
    // Getters
    public String getUsername() { return username; }
    public String getPlan() { return plan; }
}

class LegacyArchiver {
    public void save(byte[] fileContent, String destinationPath) {
        System.out.println("Guardando archivo en: " + destinationPath);
    }
}

// ---- Clase Principal Refactorizada ----
class DocumentProcessor implements DocumentProcessingSubject {
    private List<DocumentProcessingObserver> observers = new ArrayList<>();
    private ConfigurationManager configManager;
    private SystemLog log;
    
    public DocumentProcessor() {
        this.configManager = ConfigurationManager.getInstance();
        this.log = SystemLog.getInstance();
    }
    
    @Override
    public void registerObserver(DocumentProcessingObserver observer) {
        observers.add(observer);
    }
    
    @Override
    public void removeObserver(DocumentProcessingObserver observer) {
        observers.remove(observer);
    }
    
    @Override
    public void notifyObservers(DocumentProcessingEvent event) {
        for (DocumentProcessingObserver observer : observers) {
            observer.update(event);
        }
    }
    
    public void processDocument(DocumentJob job) {
        log.info("Iniciando procesamiento del trabajo...");
        
        // Validaciones
        if (!validateDocument(job)) {
            return;
        }
        
        // Conversión
        byte[] convertedFile = convertDocument(job);
        if (convertedFile == null) {
            notifyObservers(new DocumentProcessingEvent(job, "CONVERSION_ERROR", 
                "Error en la conversión del documento"));
            return;
        }
        
        // Archivo convertido listo
        notifyObservers(new DocumentProcessingEvent(job, "CONVERSION_COMPLETE", 
            "Documento convertido exitosamente", convertedFile));
        
        // Archivar
        archiveDocument(convertedFile);
        
        // Facturación
        triggerBilling(job.getRequestingUser(), job.getOutputFormat());
        
        log.info("Trabajo finalizado.");
    }
    
    private boolean validateDocument(DocumentJob job) {
        if (job.getRequestingUser() == null) {
            notifyObservers(new DocumentProcessingEvent(job, "VALIDATION_ERROR", 
                "Usuario no especificado"));
            return false;
        }
        
        File file = new File(job.getSourceFilePath());
        if (!file.exists()) {
            notifyObservers(new DocumentProcessingEvent(job, "VALIDATION_ERROR", 
                "El archivo no existe"));
            return false;
        }
        
        if (file.length() > configManager.getMaxFileSize()) {
            notifyObservers(new DocumentProcessingEvent(job, "VALIDATION_ERROR", 
                "El archivo es demasiado grande"));
            return false;
        }
        
        if (job.isHighPriority() && !job.getRequestingUser().getPlan().equals("Premium")) {
            notifyObservers(new DocumentProcessingEvent(job, "VALIDATION_ERROR", 
                "Solo usuarios Premium pueden usar alta prioridad"));
            return false;
        }
        
        notifyObservers(new DocumentProcessingEvent(job, "VALIDATION_SUCCESS", 
            "Validaciones completadas exitosamente"));
        return true;
    }
    
    private byte[] convertDocument(DocumentJob job) {
        byte[] convertedFile;
        
        switch (job.getOutputFormat()) {
            case "PDF":
                log.info("Convirtiendo a PDF...");
                convertedFile = new byte[100]; // Simulación
                break;
            case "DOCX":
                log.info("Convirtiendo a DOCX...");
                convertedFile = new byte[120]; // Simulación
                break;
            default:
                log.info("Convirtiendo a TXT...");
                convertedFile = new byte[50]; // Simulación
                break;
        }
        
        return convertedFile;
    }
    
    private void archiveDocument(byte[] convertedFile) {
        LegacyArchiver archiver = new LegacyArchiver();
        archiver.save(convertedFile, "archive/" + UUID.randomUUID().toString());
    }
    
    private void triggerBilling(User user, String format) {
        // Lógica de facturación
        notifyObservers(new DocumentProcessingEvent(null, "BILLING_TRIGGERED", 
            "Facturación procesada para usuario: " + user.getUsername()));
    }
}

// ---- Observadores Concretos ----
class EmailNotifier implements DocumentProcessingObserver {
    private EmailService emailService;
    
    public EmailNotifier() {
        this.emailService = new EmailService();
    }
    
    @Override
    public void update(DocumentProcessingEvent event) {
        if (event.getEventType().equals("CONVERSION_COMPLETE")) {
            emailService.send(event.getJob().getUserEmail(), 
                "Procesamiento completado", 
                "Su documento está listo.");
        } else if (event.getEventType().equals("VALIDATION_ERROR")) {
            emailService.send(event.getJob().getUserEmail(), 
                "Error en procesamiento", 
                event.getMessage());
        }
    }
}

// ---- SlackNotifier (requerido) ----
class SlackNotifier implements DocumentProcessingObserver {
    private SlackService slackService;
    
    public SlackNotifier() {
        this.slackService = new SlackService();
    }
    
    @Override
    public void update(DocumentProcessingEvent event) {
        String channel = "#document-processing";
        String message = "";
        
        switch (event.getEventType()) {
            case "CONVERSION_COMPLETE":
                message = "✅ Documento procesado exitosamente para: " + 
                         event.getJob().getUserEmail();
                break;
            case "VALIDATION_ERROR":
                message = "❌ Error de validación: " + event.getMessage() + 
                         " para: " + event.getJob().getUserEmail();
                break;
            case "BILLING_TRIGGERED":
                message = "💰 Facturación procesada: " + event.getMessage();
                break;
            default:
                return; // No procesar otros eventos
        }
        
        slackService.sendMessage(channel, message);
    }
}

// ---- Clases de Servicio (simuladas) ----
class EmailService {
    public void send(String to, String subject, String body) {
        System.out.println("Email enviado a: " + to + " - Asunto: " + subject);
    }
}

class SlackService {
    public void sendMessage(String channel, String message) {
        System.out.println("Slack message to " + channel + ": " + message);
    }
}

class ConfigurationManager {
    private static ConfigurationManager instance;
    
    private ConfigurationManager() {}
    
    public static ConfigurationManager getInstance() {
        if (instance == null) {
            instance = new ConfigurationManager();
        }
        return instance;
    }
    
    public long getMaxFileSize() {
        return 10 * 1024 * 1024; // 10MB
    }
}

class SystemLog {
    private static SystemLog instance;
    
    private SystemLog() {}
    
    public static SystemLog getInstance() {
        if (instance == null) {
            instance = new SystemLog();
        }
        return instance;
    }
    
    public void info(String message) {
        System.out.println("INFO: " + message);
    }
    
    public void error(String message) {
        System.out.println("ERROR: " + message);
    }
}
}

// ---- Cliente de Ejemplo ----
