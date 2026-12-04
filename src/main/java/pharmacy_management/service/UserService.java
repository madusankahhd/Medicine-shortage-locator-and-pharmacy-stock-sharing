package pharmacy_management.service;

import org.springframework.stereotype.Service;
import pharmacy_management.entity.user;
import pharmacy_management.repository.UserRepository;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public user registerUser(user newUser) {
        if (userRepository.existsByEmail(newUser.getEmail())) {
            throw new RuntimeException("Email already registered");
        }
        newUser.setActive(true);
        return userRepository.save(newUser);
    }

    public Optional<user> login(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(u -> u.isActive() && u.getPassword() != null && u.getPassword().equals(password));
    }

    public List<user> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<user> getUserById(String userId) {
        return userRepository.findById(userId);
    }
}