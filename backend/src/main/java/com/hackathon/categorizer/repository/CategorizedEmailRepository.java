package com.hackathon.categorizer.repository;

import com.hackathon.categorizer.entity.CategorizedEmail;
import com.hackathon.categorizer.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategorizedEmailRepository extends JpaRepository<CategorizedEmail, Long> {
    List<CategorizedEmail> findByUserAndCategoryOrderByDateReceivedDesc(User user, String category);
    List<CategorizedEmail> findByUserOrderByDateReceivedDesc(User user);
    boolean existsByMessageId(String messageId);
}
