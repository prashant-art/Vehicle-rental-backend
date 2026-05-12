package com.vehicle_rental_system.rental.repository;

import com.vehicle_rental_system.rental.model.enums.UserRole;
import com.vehicle_rental_system.rental.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
// MongoRepository<Entity_Type, ID_Type>
public interface UserRepository extends MongoRepository<User, String> {

    // 🔍 Email se user dhundhna - Login ke time use hoga
    // MongoDB automatically is method ko implement kar dega
    Optional<User> findByEmail(String email);

    // ✅ Check karna ki email already exist karti hai ya nahi
    boolean existsByEmail(String email);

    // 👥 Role ke hisaab se saare users laana
    // Jaise - saare CUSTOMER ek saath, saare AGENCY_OWNER ek saath
    List<User> findByRole(UserRole role);

    // 🔍 Name se search karna (partial match - "contains")
    // Jaise "Raj" search karo to "Rajesh", "Raju" sab aa jayenge
    List<User> findByNameContainingIgnoreCase(String name);

    // ✅ Active users ki list (jo account enabled hai)
    List<User> findByIsActiveTrue();

    // 📊 Ek specific role ke kitne users hain - count karne ke liye
    long countByRole(UserRole role);

    // 🔍 Email domain ke hisaab se search (optional - advanced use case)
    // Jaise "@gmail.com" wale sare users
    List<User> findByEmailEndingWith(String domain);
}