package com.personaltool;

import com.personaltool.model.Recruiter;
import com.personaltool.service.EmailService;
import com.personaltool.service.FileReaderService;
import com.personaltool.service.TemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.Properties;
import java.util.Random;

public class ColdEmailApp {

    private static final Logger logger = LoggerFactory.getLogger(ColdEmailApp.class);
    private static final String APPLICATION_PROPERTIES = "application.properties";

    public static void main(String[] args) {
        Properties appProperties = loadProperties();
        if (appProperties == null) {
            logger.error("Failed to load application properties. Exiting.");
            return;
        }

        // Environment variables for sensitive credentials
        String gmailUsername = System.getenv("GMAIL_USERNAME");
        String gmailAppPassword = System.getenv("GMAIL_APP_PASSWORD");

        if (gmailUsername == null || gmailUsername.isEmpty() || gmailAppPassword == null || gmailAppPassword.isEmpty()) {
            logger.error("GMAIL_USERNAME and GMAIL_APP_PASSWORD environment variables must be set.");
            return;
        }

        EmailService emailService = new EmailService(gmailUsername, gmailAppPassword);
        FileReaderService fileReaderService = new FileReaderService();
        TemplateService templateService = new TemplateService();

        String recruitersFilePath = appProperties.getProperty("input.file.path");
        String templateFilePath = appProperties.getProperty("template.file.path");
        String resumeFilePath = appProperties.getProperty("resume.path");
        String emailSubjectTemplate = appProperties.getProperty("email.subject");

        int minDelaySeconds = Integer.parseInt(appProperties.getProperty("email.delay.min.seconds", "5"));
        int maxDelaySeconds = Integer.parseInt(appProperties.getProperty("email.delay.max.seconds", "10"));
        int maxRetries = Integer.parseInt(appProperties.getProperty("email.retry.attempts", "3"));

        // Ensure input directory and resume file exist
        if (!Files.exists(Paths.get("input"))) {
            try {
                Files.createDirectories(Paths.get("input"));
                logger.info("Created 'input' directory.");
            } catch (IOException e) {
                logger.error("Failed to create 'input' directory: {}", e.getMessage());
                return;
            }
        }
        if (!Files.exists(Paths.get(resumeFilePath))) {
            logger.error("Resume file not found at: {}. Please place your resume.pdf in the project root.", resumeFilePath);
            return;
        }


        List<Recruiter> recruiters = fileReaderService.readRecruitersFromCsv(recruitersFilePath);
        if (recruiters.isEmpty()) {
            logger.warn("No recruiters found in {}. Exiting.", recruitersFilePath);
            return;
        }

        String emailTemplate = fileReaderService.readTemplate(templateFilePath);
        if (emailTemplate.isEmpty()) {
            logger.error("Email template not found or is empty at: {}. Exiting.", templateFilePath);
            return;
        }

        Random random = new Random();

        for (Recruiter recruiter : recruiters) {
            String personalizedBody = templateService.personalize(emailTemplate, recruiter);
            String personalizedSubject = emailSubjectTemplate.replace("{{name}}", recruiter.getName());

            boolean emailSent = false;
            int attempts = 0;
            while (!emailSent && attempts < maxRetries) {
                attempts++;
                logger.info("Attempt {} to send email to {} ({})...", attempts, recruiter.getName(), recruiter.getEmail());
                emailSent = emailService.sendEmail(recruiter.getEmail(), personalizedSubject, personalizedBody, resumeFilePath);

                if (emailSent) {
                    logger.info("Successfully sent email to {} ({})", recruiter.getName(), recruiter.getEmail());
                } else {
                    logger.warn("Failed to send email to {} ({}) on attempt {}.", recruiter.getName(), recruiter.getEmail(), attempts);
                    if (attempts < maxRetries) {
                        logger.info("Retrying in 5 seconds...");
                        try {
                            Thread.sleep(5000); // Fixed delay for retries
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                            logger.error("Retry delay interrupted.", e);
                        }
                    }
                }
            }

            if (!emailSent) {
                logger.error("Permanently failed to send email to {} ({}) after {} attempts.", recruiter.getName(), recruiter.getEmail(), maxRetries);
            }

            // Apply rate limiting delay between emails
            if (recruiters.indexOf(recruiter) < recruiters.size() - 1) { // Don't delay after the last email
                int delay = random.nextInt(maxDelaySeconds - minDelaySeconds + 1) + minDelaySeconds;
                logger.info("Waiting for {} seconds before sending next email...", delay);
                try {
                    Thread.sleep(delay * 1000L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    logger.error("Email sending delay interrupted.", e);
                }
            }
        }

        logger.info("Cold email application finished.");
    }

    private static Properties loadProperties() {
        Properties properties = new Properties();
        try (InputStream input = ColdEmailApp.class.getClassLoader().getResourceAsStream(APPLICATION_PROPERTIES)) {
            if (input == null) {
                logger.error("Sorry, unable to find {}", APPLICATION_PROPERTIES);
                return null;
            }
            properties.load(input);
        } catch (IOException ex) {
            logger.error("Error loading properties file: {}", ex.getMessage());
            return null;
        }
        return properties;
    }
}
