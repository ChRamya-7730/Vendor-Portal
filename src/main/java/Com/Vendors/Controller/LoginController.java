package Com.Vendors.Controller;


import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Com.Vendors.Entity.User;
import Com.Vendors.Repo.UserRepository;

@RestController
@RequestMapping("/api")
public class LoginController {

    @Autowired
    private UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
        String email = loginData.get("email");
        String password = loginData.get("password");
        String role = loginData.get("role");

        // Use the repository method to find a user by email and role
        Optional<User> user = userRepository.findByEmailAndRole(email, role);

        if (user.isPresent()) {
            User u = user.get();
            // Check password match
            if (u.getPassword().equals(password)) {
                return ResponseEntity.ok(Map.of("success", true));
            }
        }

        return ResponseEntity.ok(Map.of("success", false)); // Invalid credentials
    }
}
