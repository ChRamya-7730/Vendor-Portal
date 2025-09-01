package Com.Vendors.Repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import Com.Vendors.Entity.Quotation;
import Com.Vendors.Entity.VendorQuote;

public interface QuotationRepository extends JpaRepository<Quotation, Long> {

	List<VendorQuote> findByApprovedTrue();

	
}

