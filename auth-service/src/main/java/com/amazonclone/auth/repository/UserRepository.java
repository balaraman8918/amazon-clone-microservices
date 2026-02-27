package com.amazonclone.auth.repository;

import com.amazonclone.auth.model.Role;
import com.amazonclone.auth.model.User;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<User, String> {
    Optional<User> findByEmail(String email);
    boolean existsByEmail(String email);
    boolean existsByVendorProfileSlug(String slug);
    List<User> findByRole(Role role);
}
