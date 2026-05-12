package com.vehicle_rental_system.rental.controller;

import com.vehicle_rental_system.rental.model.ContactMessage;
import com.vehicle_rental_system.rental.repository.ContactRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/contact")
@CrossOrigin(origins = "*")
public class ContactController {

    @Autowired
    private ContactRepository contactRepository;

    // 📝 Send contact message (Public)
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody Map<String, String> request) {

        String name = request.get("name");
        String email = request.get("email");
        String message = request.get("message");

        // Validation
        if (name == null || name.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Name is required"));
        }
        if (email == null || email.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Email is required"));
        }
        if (message == null || message.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(errorResponse("Message is required"));
        }

        // Save message
        ContactMessage contactMessage = ContactMessage.builder()
                .name(name)
                .email(email)
                .message(message)
                .createdAt(LocalDateTime.now())
                .isRead(false)
                .build();

        contactRepository.save(contactMessage);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "✅ Message sent successfully! We'll get back to you soon.");
        return ResponseEntity.ok(response);
    }

    // 📋 Get all messages (Admin only)
    @GetMapping("/messages")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getAllMessages() {
        List<ContactMessage> messages = contactRepository.findAll();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("data", messages);
        response.put("count", messages.size());
        return ResponseEntity.ok(response);
    }

    // 📋 Get unread messages count (Admin only)
    @GetMapping("/unread/count")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> getUnreadCount() {
        List<ContactMessage> unread = contactRepository.findByIsReadFalse();

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("unreadCount", unread.size());
        return ResponseEntity.ok(response);
    }

    // ✅ Mark message as read (Admin only)
    @PatchMapping("/messages/{id}/read")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> markAsRead(@PathVariable String id) {
        ContactMessage message = contactRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Message not found"));

        message.setRead(true);
        contactRepository.save(message);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Message marked as read");
        return ResponseEntity.ok(response);
    }

    // ❌ Delete message (Admin only)
    @DeleteMapping("/messages/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Map<String, Object>> deleteMessage(@PathVariable String id) {
        contactRepository.deleteById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Message deleted successfully");
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> errorResponse(String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("success", false);
        error.put("message", message);
        return error;
    }
}