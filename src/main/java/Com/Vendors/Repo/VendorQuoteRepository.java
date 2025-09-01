package Com.Vendors.Repo;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import Com.Vendors.Entity.VendorQuote;

public interface VendorQuoteRepository extends JpaRepository<VendorQuote, Long> {
    List<VendorQuote> findByVendorEmail(String vendorEmail);
    Optional<VendorQuote> findByVendorEmailAndQuotationId(String vendorEmail, Long quotationId);
    List<VendorQuote> findByApprovedTrue();
}
