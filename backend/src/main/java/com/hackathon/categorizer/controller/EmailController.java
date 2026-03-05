package com.hackathon.categorizer.controller;

import com.hackathon.categorizer.entity.CategorizedEmail;
import com.hackathon.categorizer.entity.User;
import com.hackathon.categorizer.repository.CategorizedEmailRepository;
import com.hackathon.categorizer.repository.UserRepository;
import com.hackathon.categorizer.service.GmailSyncService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/emails")
public class EmailController {

    private final CategorizedEmailRepository emailRepository;
    private final UserRepository userRepository;
    private final GmailSyncService syncService;

    public EmailController(CategorizedEmailRepository emailRepository, UserRepository userRepository, GmailSyncService syncService) {
        this.emailRepository = emailRepository;
        this.userRepository = userRepository;
        this.syncService = syncService;
    }

    @GetMapping
    public ResponseEntity<?> getEmails(@AuthenticationPrincipal OAuth2User principal, 
                                       @RequestParam(required = false) String category) {
        Optional<User> user = getUser(principal);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }

        List<CategorizedEmail> emails;
        if (category != null && !category.isEmpty() && !category.equalsIgnoreCase("All")) {
            emails = emailRepository.findByUserAndCategoryOrderByDateReceivedDesc(user.get(), category);
        } else {
            emails = emailRepository.findByUserOrderByDateReceivedDesc(user.get());
        }

        return ResponseEntity.ok(emails);
    }

    @PostMapping("/sync")
    public ResponseEntity<?> syncEmails(@AuthenticationPrincipal OAuth2User principal) {
        Optional<User> user = getUser(principal);
        if (user.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Not authenticated"));
        }

        List<CategorizedEmail> newEmails = syncService.syncEmailsForUser(user.get());
        return ResponseEntity.ok(Map.of("message", "Sync complete", "newEmailsCount", newEmails.size()));
    }

    private Optional<User> getUser(OAuth2User principal) {
        if (principal == null) return Optional.empty();
        String email = principal.getAttribute("email");
        return userRepository.findByEmail(email);
    }
}
