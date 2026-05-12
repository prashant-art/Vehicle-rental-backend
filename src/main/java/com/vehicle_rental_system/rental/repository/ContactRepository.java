package com.vehicle_rental_system.rental.repository;

import com.vehicle_rental_system.rental.model.ContactMessage;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactRepository extends MongoRepository<ContactMessage, String> {

    // Get unread messages
    List<ContactMessage> findByIsReadFalse();

    // Get messages by email
    List<ContactMessage> findByEmailOrderByCreatedAtDesc(String email);
}