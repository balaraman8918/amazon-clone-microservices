package com.amazonclone.auth.service;

import com.amazonclone.auth.model.Address;
import com.amazonclone.auth.model.Role;
import com.amazonclone.auth.model.User;
import com.amazonclone.auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public User getProfile(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public User updateProfile(String userId, Map<String, String> updates) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        if (updates.containsKey("name")) user.setName(updates.get("name"));
        if (updates.containsKey("email")) user.setEmail(updates.get("email").toLowerCase());
        if (updates.containsKey("password") && !updates.get("password").isBlank()) {
            user.setPassword(passwordEncoder.encode(updates.get("password")));
        }
        return userRepository.save(user);
    }

    public List<Address> getAddresses(String userId) {
        return getProfile(userId).getAddresses();
    }

    public List<Address> addAddress(String userId, Address address) {
        User user = getProfile(userId);
        address.setId(UUID.randomUUID().toString());
        if (address.isDefault() || user.getAddresses().isEmpty()) {
            user.getAddresses().forEach(a -> a.setDefault(false));
            address.setDefault(true);
        }
        user.getAddresses().add(address);
        return userRepository.save(user).getAddresses();
    }

    public List<Address> updateAddress(String userId, String addressId, Address updated) {
        User user = getProfile(userId);
        List<Address> addresses = user.getAddresses();
        Address existing = addresses.stream()
                .filter(a -> a.getId().equals(addressId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Address not found"));
        if (updated.isDefault()) {
            addresses.forEach(a -> a.setDefault(false));
        }
        existing.setFullName(updated.getFullName());
        existing.setAddressLine1(updated.getAddressLine1());
        existing.setAddressLine2(updated.getAddressLine2());
        existing.setCity(updated.getCity());
        existing.setState(updated.getState());
        existing.setPostalCode(updated.getPostalCode());
        existing.setCountry(updated.getCountry());
        existing.setPhone(updated.getPhone());
        existing.setDefault(updated.isDefault());
        return userRepository.save(user).getAddresses();
    }

    public List<Address> deleteAddress(String userId, String addressId) {
        User user = getProfile(userId);
        user.getAddresses().removeIf(a -> a.getId().equals(addressId));
        return userRepository.save(user).getAddresses();
    }

    // ─── Admin Operations ─────────────────────────────────────────────────────

    public List<User> getAllUsers() {
        List<User> users = userRepository.findAll();
        users.forEach(u -> u.setPassword(null));
        return users;
    }

    public List<User> getAllVendors() {
        List<User> vendors = userRepository.findByRole(Role.VENDOR);
        vendors.forEach(u -> u.setPassword(null));
        return vendors;
    }

    public User updateUserRole(String userId, String roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setRole(Role.valueOf(roleName.toUpperCase()));
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }

    public void deleteUser(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new RuntimeException("User not found");
        }
        userRepository.deleteById(userId);
    }

    public User approveVendor(String vendorId) {
        User user = userRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        if (user.getVendorProfile() == null) throw new RuntimeException("User is not a vendor");
        user.getVendorProfile().setApproved(true);
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }

    public User toggleVendorActive(String vendorId) {
        User user = userRepository.findById(vendorId)
                .orElseThrow(() -> new RuntimeException("Vendor not found"));
        if (user.getVendorProfile() == null) throw new RuntimeException("User is not a vendor");
        user.getVendorProfile().setActive(!user.getVendorProfile().isActive());
        User saved = userRepository.save(user);
        saved.setPassword(null);
        return saved;
    }
}
