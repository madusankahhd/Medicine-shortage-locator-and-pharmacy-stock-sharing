package pharmacy_management.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import pharmacy_management.entity.user;
import pharmacy_management.repository.UserRepository;

@Component
public class SharedAdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;

    public SharedAdminInitializer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {

        String email = "admin@medicare.com";

        if (!userRepository.existsByEmail(email)) {

            user admin = new user(
                    "Medicare Administrator",
                    email,
                    "Medicare@123",
                    "0770000000",
                    "ADMIN",
                    true
            );

            userRepository.save(admin);

            System.out.println("Shared admin account created successfully!");

        } else {
            System.out.println("Shared admin account already exists!");
        }
    }
}