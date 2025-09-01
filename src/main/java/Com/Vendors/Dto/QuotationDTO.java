package Com.Vendors.Dto;
public class QuotationDTO {
    private Long quotationId;
    private String rawMaterial;
    private int quantity;
    private boolean approved;

    public QuotationDTO(Long quotationId, String rawMaterial, int quantity, boolean approved) {
        this.quotationId = quotationId;
        this.rawMaterial = rawMaterial;
        this.quantity = quantity;
        this.approved = approved;
    }

	public Long getQuotationId() {
		return quotationId;
	}

	public void setQuotationId(Long quotationId) {
		this.quotationId = quotationId;
	}

	public String getRawMaterial() {
		return rawMaterial;
	}

	public void setRawMaterial(String rawMaterial) {
		this.rawMaterial = rawMaterial;
	}

	public int getQuantity() {
		return quantity;
	}

	public void setQuantity(int quantity) {
		this.quantity = quantity;
	}

	public boolean isApproved() {
		return approved;
	}

	public void setApproved(boolean approved) {
		this.approved = approved;
	}

    
}

