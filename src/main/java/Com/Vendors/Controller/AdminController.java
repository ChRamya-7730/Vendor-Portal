package Com.Vendors.Controller;


import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import Com.Vendors.Entity.Quotation;
import Com.Vendors.Entity.User;
import Com.Vendors.Entity.VendorQuote;
import Com.Vendors.Repo.QuotationRepository;
import Com.Vendors.Repo.UserRepository;
import Com.Vendors.Repo.VendorQuoteRepository;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    @Autowired
    private QuotationRepository quotationRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private VendorQuoteRepository vendorQuoteRepository;

    @Transactional
    @PostMapping("/create-quotation")
    public ResponseEntity<?> createQuotation(@RequestBody Map<String, Integer> materials) {
        try {
            for (Map.Entry<String, Integer> entry : materials.entrySet()) {
                Quotation q = new Quotation();
                q.setRawMaterial(entry.getKey());
                q.setQuantity(entry.getValue());
     
                quotationRepository.save(q);
            }

            // Fetch all vendors
            List<User> vendors = userRepository.findByRole("vendor");

            // Email notification to each vendor
            for (User vendor : vendors) {
            	SimpleMailMessage message = new SimpleMailMessage();
            	String recipientEmail = vendor.getEmail();

            	logger.info("Sending quotation notification email to vendor: {}", recipientEmail);

            	message.setTo(recipientEmail);
            	message.setSubject("📩 New Quotation Available - Action Required");

            	StringBuilder emailBody = new StringBuilder();
				emailBody.append("Dear Vendor,\n\n")
				 .append("A new quotation request has been created by the Admin.\n")
				 .append("You are requested to log in to the RFQ portal and submit your quote at your earliest convenience.\n\n")
				 .append("Thank you for your continued support.\n\n")
				 .append("Best Regards,\n")
				 .append("RFQ Portal Team");

            	message.setText(emailBody.toString());
            	mailSender.send(message);

            	logger.info("Quotation notification email sent successfully to vendor: {}", recipientEmail);

            }

            logger.info("Quotation created and emails sent to all vendors successfully.");
            return ResponseEntity.ok(Map.of("message", "Quotation created and email sent to all vendors"));
        } catch (Exception e) {
            logger.error("Error occurred while creating quotation", e);
            return ResponseEntity.status(500).body("Error occurred while creating quotation");
        }
    }

    @GetMapping("/vendor-quotes")
    public ResponseEntity<?> getAllVendorQuotes() {
        try {
            List<VendorQuote> quotes = vendorQuoteRepository.findAll();
            return ResponseEntity.ok(quotes);
        } catch (Exception e) {
            logger.error("Error occurred while fetching vendor quotes", e);
            return ResponseEntity.status(500).body("Error occurred while fetching vendor quotes");
        }
    }

    @PutMapping("/approve-lowest/{quotationId}")
    public ResponseEntity<?> approveLowestQuote(@PathVariable Long quotationId) {
        try {
            List<VendorQuote> quotes = vendorQuoteRepository.findAll()
                .stream()
                .filter(q -> q.getQuotationId().equals(quotationId))
                .toList();

            if (quotes.isEmpty()) {
                return ResponseEntity.badRequest().body("No quotes found for this quotation.");
            }

            // Find the lowest price quote
            VendorQuote lowest = quotes.stream()
                .min((q1, q2) -> Double.compare(q1.getPrice(), q2.getPrice()))
                .orElse(null);

            if (lowest != null) {
                lowest.setApproved(true);
                vendorQuoteRepository.save(lowest);

                // Email to vendor
                SimpleMailMessage message = new SimpleMailMessage();
                message.setTo(lowest.getVendorEmail());
                message.setSubject("Your Quotation is Approved");
                message.setText("Congratulations! Your quote for quotation ID " + quotationId + " has been approved by the admin.");
                mailSender.send(message);

                logger.info("Lowest quote for quotation ID {} approved and vendor notified.", quotationId);
                return ResponseEntity.ok(Map.of("message", "Lowest quote approved", "vendor", lowest.getVendorEmail()));
            }

            return ResponseEntity.status(500).body("Failed to approve quote.");
        } catch (Exception e) {
            logger.error("Error occurred while approving the lowest quote", e);
            return ResponseEntity.status(500).body("Error occurred while approving the lowest quote");
        }
    }
    @GetMapping("/approved-quotes")
    public List<VendorQuote> getApprovedVendorQuotes() {
        return vendorQuoteRepository.findByApprovedTrue();
    }
}
