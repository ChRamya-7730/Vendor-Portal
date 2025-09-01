package Com.Vendors.Controller;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.*;

import Com.Vendors.Dto.QuotationRequest;
import Com.Vendors.Entity.Quotation;
import Com.Vendors.Entity.User;
import Com.Vendors.Repo.QuotationRepository;
import Com.Vendors.Repo.UserRepository;
@RestController
@RequestMapping("/api/quotation")
public class QuotationController {

    @Autowired
    private QuotationRepository quotationRepository;
   
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private JavaMailSender javaMailSender;

    @PostMapping("/create")
    public ResponseEntity<?> createQuotation(@RequestBody QuotationRequest request) {
    	try {
        HashMap <String, Integer> materials = new HashMap<>();
        materials.put("cotton", request.getCotton());
        materials.put("silk", request.getSilk());
        materials.put("nylon", request.getNylon());
        materials.put("wool", request.getWool());

        materials.forEach((rawMaterial, quantity) -> {
            Quotation quotation = new Quotation();
            quotation.setRawMaterial(rawMaterial);
            quotation.setQuantity(quantity);
            quotationRepository.save(quotation);
        });
        
     // Fetch all vendors
        List<User> vendors = userRepository.findByRole("vendor");

        // Email notification to each vendor
        for (User vendor : vendors) {
        	  // Send a registration confirmation email
        	SimpleMailMessage message = new SimpleMailMessage();
        	message.setTo(vendor.getEmail());
        	message.setSubject("New Quotation Available - Action Required");

        	StringBuilder mailContent = new StringBuilder();
        	mailContent.append("Dear ").append(vendor.getName()).append(",\n\n");
        	mailContent.append("A new quotation has been created by the Admin in the RFQ Portal.\n");
        	mailContent.append("You're invited to review and submit your price quote.\n\n");
        	mailContent.append("👉 Please log in to the vendor portal at your earliest convenience to respond.\n\n");
        	mailContent.append("Best regards,\n");
        	mailContent.append("RFQ Portal Team");

        	message.setText(mailContent.toString());
        	javaMailSender.send(message);
        	return ResponseEntity.ok("Quotation created successfully");

        }
        	}catch (Exception e) {
        	System.out.println("error"+e);
            // Handle any exceptions and return failure response
        	return ResponseEntity.ok("error occured while submitting");        }        
        
        return ResponseEntity.ok("Quotation created successfully");
        
    }

}