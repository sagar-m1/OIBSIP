package com.library.library_management.service;

import com.library.library_management.entity.ContactMessage;
import com.library.library_management.enums.MessageStatus;
import com.library.library_management.exception.ResourceNotFoundException;
import com.library.library_management.repository.ContactMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ContactMessageService {
    private final ContactMessageRepository messageRepository;

    public ContactMessageService(ContactMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    @Transactional
    public ContactMessage submitMessage(ContactMessage message) {
        message.setName(requireText(message.getName(), "Name is required"));
        message.setEmail(requireText(message.getEmail(), "Email is required").toLowerCase());
        message.setSubject(requireText(message.getSubject(), "Subject is required"));
        message.setMessage(requireText(message.getMessage(), "Message is required"));
        message.setStatus(MessageStatus.OPEN);
        return messageRepository.save(message);
    }

    @Transactional(readOnly = true)
    public List<ContactMessage> getAllMessages() {
        return messageRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public ContactMessage getMessageById(Long id) {
        return messageRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Message not found"));
    }

    @Transactional
    public ContactMessage updateStatus(Long id, MessageStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("Status is required");
        }
        ContactMessage message = getMessageById(id);
        message.setStatus(status);
        return messageRepository.save(message);
    }

    @Transactional
    public ContactMessage replyToMessage(Long id, String reply) {
        if (reply == null || reply.isBlank()) {
            throw new IllegalArgumentException("Reply cannot be empty");
        }
        String trimmed = reply.trim();
        if (trimmed.length() > 3000) {
            throw new IllegalArgumentException("Reply must be at most 3000 characters");
        }
        ContactMessage message = getMessageById(id);
        message.setAdminReply(trimmed);
        message.setStatus(MessageStatus.RESOLVED);
        message.setRepliedAt(LocalDateTime.now());
        return messageRepository.save(message);
    }

    private String requireText(String value, String error) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(error);
        }
        return value.trim();
    }
}
