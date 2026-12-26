package com.library.library_management.repository;

import com.library.library_management.entity.ContactMessage;
import com.library.library_management.enums.MessageStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ContactMessageRepository extends JpaRepository<ContactMessage,Long> {

    List<ContactMessage> findByStatusOrderByCreatedAtDesc(
            MessageStatus status);

    List<ContactMessage> findAllByOrderByCreatedAtDesc();
}
