package Com.Vendors.Controller;

import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import Com.Vendors.Entity.User;
import Com.Vendors.Repo.UserRepository;

@RestController
@RequestMapping("/api")
public class UserController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JavaMailSender javaMailSender;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
    	try {
    		
    		Optional<User> existingUser = userRepository.findById(user.getEmail());
    	    
    	    if (existingUser.isPresent()) {
    	    	return ResponseEntity.ok().body(Map.of("created", true));
    	    }
    	    
    		else
    		{
        // Create user object and save to the database
        
        userRepository.save(user);

        // Send a registration confirmation email
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(user.getEmail());
        message.setSubject("Welcome to the RFQ Portal - Registration Successful");

        StringBuilder mailContent = new StringBuilder();
        mailContent.append("Dear ").append(user.getName()).append(",\n\n");
        mailContent.append("Welcome to the RFQ (Request for Quotation) Portal!\n\n");
        mailContent.append("Your account has been successfully registered. Below are your login credentials:\n");
        mailContent.append("--------------------------------------------------\n");
        mailContent.append("Email: ").append(user.getEmail()).append("\n");
        mailContent.append("Password: ").append(user.getPassword()).append("\n");
        mailContent.append("--------------------------------------------------\n\n");
        mailContent.append("Please keep this information safe and secure.\n\n");
        mailContent.append("Regards,\n");
        mailContent.append("RFQ Portal Team");

        message.setText(mailContent.toString());
        javaMailSender.send(message);
      return ResponseEntity.ok().body(Map.of("success", true));

    }
    	}catch (Exception e) {
    	System.out.println("error"+e);
        // Handle any exceptions and return failure response
        return ResponseEntity.status(500).body(Map.of("success", false, "message", "Registration failed"));
    }
}
}
