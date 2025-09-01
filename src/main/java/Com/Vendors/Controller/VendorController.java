package Com.Vendors.Controller;

import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import Com.Vendors.Dto.QuotationDTO;
import Com.Vendors.Entity.Quotation;
import Com.Vendors.Entity.User;
import Com.Vendors.Entity.VendorQuote;
import Com.Vendors.Repo.QuotationRepository;
import Com.Vendors.Repo.UserRepository;
import Com.Vendors.Repo.VendorQuoteRepository;

@RestController
@RequestMapping("/api/vendor")
public class VendorController {

    private static final Logger logger = LoggerFactory.getLogger(VendorController.class);

    @Autowired
    private QuotationRepository quotationRepository;

    @Autowired
    private VendorQuoteRepository vendorQuoteRepository;
    
    @Autowired
    private UserRepository userRepo;

    @Autowired
    private JavaMailSender mailSender;

    // Submit vendor quotes
    @PostMapping("/submit-quote")
    public ResponseEntity<String> submitQuote(@RequestBody List<VendorQuote> quotes) {
    	StringBuilder emailBody = new StringBuilder();
        for (VendorQuote quote : quotes) {
            // Validate required fields
            if (quote.getQuotationId() == null || quote.getVendorEmail() == null || quote.getPrice() == null) {
                return ResponseEntity.badRequest().body("Invalid quote data provided.");
            }

            // Check if this vendor already submitted a quote for this quotation
            Optional<VendorQuote> existing = vendorQuoteRepository
                    .findByVendorEmailAndQuotationId(quote.getVendorEmail(), quote.getQuotationId());

            if (existing.isPresent()) {
                return ResponseEntity.badRequest().body("Quote already submitted for Quotation ID: " + quote.getQuotationId());
            }

            quote.setSubmittedAt(java.time.LocalDateTime.now());
            vendorQuoteRepository.save(quote);

            emailBody.append("Vendor: ").append(quote.getVendorEmail())
                     .append(", Quotation ID: ").append(quote.getQuotationId())
                     .append(", Price: ").append(quote.getPrice()).append("\n");
        }

        // Send email to admin
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo("jagadeeshthota75@gmail.com"); // You can externalize this in application.properties
        message.setSubject("New Quote Submission from Vendor");

        
          emailBody.append("Dear Admin,\n\n")
         .append("A new quote has been submitted by a vendor.\n\n")
         .append("Quote Details:\n")
         .append(quotes.toString()) // You can customize this if quotes is a list or object
         .append("\n\nPlease login to the RFQ portal to review and take appropriate action.\n\n")
         .append("Regards,\n")
         .append("RFQ Portal Notification System");

        message.setText(emailBody.toString());
        mailSender.send(message);

        logger.info("Email sent to admin with vendor quote submission details.");

        return ResponseEntity.ok("Quotes submitted successfully.");
    }
    
    @GetMapping("/quotations")
    public ResponseEntity<List<QuotationDTO>> getUnsubmittedQuotations(@RequestParam String vendorEmail) {
    	Optional<User>existing= userRepo.findById(vendorEmail);
    	if(existing.isPresent())
    	{
    	List<Quotation> allQuotations = quotationRepository.findAll();

    	Set<Long> submittedQuotationIds = vendorQuoteRepository.findByVendorEmail(vendorEmail)
    	        .stream()
    	        .map(VendorQuote::getQuotationId)
    	        .collect(Collectors.toSet());

    	List<QuotationDTO> result = allQuotations.stream()
    	        .filter(q -> !submittedQuotationIds.contains(q.getId()))
    	        .map(q -> new QuotationDTO(q.getId(), q.getRawMaterial(), q.getQuantity(), false))
    	        .collect(Collectors.toList());

    	return ResponseEntity.ok(result);        
    }
    	 else {
    	        // Return empty list if user not found
    	        return ResponseEntity.ok(Collections.emptyList());
    	    }
    }
}
