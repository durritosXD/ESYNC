package com.hackathon.categorizer.service;

import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.gmail.Gmail;
import com.google.api.services.gmail.model.ListMessagesResponse;
import com.google.api.services.gmail.model.Message;
import com.google.api.services.gmail.model.MessagePartHeader;
import com.hackathon.categorizer.entity.CategorizedEmail;
import com.hackathon.categorizer.entity.User;
import com.hackathon.categorizer.repository.CategorizedEmailRepository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

@Service
public class GmailSyncService {

    private final CategorizedEmailRepository emailRepository;

    public GmailSyncService(CategorizedEmailRepository emailRepository) {
        this.emailRepository = emailRepository;
    }

    private Gmail getGmailService(String accessToken) {
        return new Gmail.Builder(
                new NetHttpTransport(),
                GsonFactory.getDefaultInstance(),
                request -> request.getHeaders().setAuthorization("Bearer " + accessToken)
        ).setApplicationName("SmartInboxCategorizer").build();
    }

    public List<CategorizedEmail> syncEmailsForUser(User user) {
        List<CategorizedEmail> savedEmails = new ArrayList<>();
        if (user.getGoogleAccessToken() == null) {
            return savedEmails;
        }

        try {
            Gmail gmail = getGmailService(user.getGoogleAccessToken());
            
            // Query for emails newer than 2 days
            String query = "newer_than:2d";
            ListMessagesResponse response = gmail.users().messages().list("me").setQ(query).execute();
            List<Message> messages = response.getMessages();

            if (messages != null) {
                for (Message msg : messages) {
                    if (emailRepository.existsByMessageId(msg.getId())) {
                        continue; // Skip if already processed
                    }

                    Message detailedMsg = gmail.users().messages().get("me", msg.getId()).setFormat("metadata").execute();
                    
                    String subject = "";
                    String sender = "";
                    
                    for (MessagePartHeader header : detailedMsg.getPayload().getHeaders()) {
                        if ("Subject".equalsIgnoreCase(header.getName())) {
                            subject = header.getValue();
                        } else if ("From".equalsIgnoreCase(header.getName())) {
                            sender = header.getValue();
                        }
                    }

                    String snippet = detailedMsg.getSnippet();
                    String category = categorizeEmail(subject, snippet);
                    
                    LocalDateTime dateReceived = LocalDateTime.ofInstant(
                            Instant.ofEpochMilli(detailedMsg.getInternalDate()), ZoneId.systemDefault());

                    CategorizedEmail emailEntity = new CategorizedEmail();
                    emailEntity.setUser(user);
                    emailEntity.setMessageId(detailedMsg.getId());
                    emailEntity.setSubject(subject);
                    emailEntity.setSender(sender);
                    emailEntity.setSnippet(snippet);
                    emailEntity.setCategory(category);
                    emailEntity.setDateReceived(dateReceived);

                    savedEmails.add(emailRepository.save(emailEntity));
                }
            }
        } catch (Exception e) {
            System.err.println("Error syncing emails: " + e.getMessage());
            e.printStackTrace();
        }
        
        return savedEmails;
    }

    private String categorizeEmail(String subject, String snippet) {
        String content = (subject + " " + snippet).toLowerCase();
        
        if (content.contains("hackathon") || content.contains("hack")) {
            return "Hackathon";
        } else if (content.contains("event") || content.contains("webinar") || content.contains("invitation")) {
            return "Events";
        } else if (content.contains("exam") || content.contains("quiz") || content.contains("test") || content.contains("marks")) {
            return "Exam information";
        } else if (content.contains("payment") || content.contains("invoice") || content.contains("receipt") || content.contains("bill")) {
            return "Payment information";
        } else if (content.contains("on duty") || content.contains("od") || content.contains("leave")) {
            return "ODs"; // Internal university stuff
        } else if (content.contains("important") || content.contains("urgent") || content.contains("alert")) {
            return "Important announcement";
        }
        
        return "Other";
    }
}
