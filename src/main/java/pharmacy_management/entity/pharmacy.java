package pharmacy_management.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "pharmacies")
public class pharmacy {

    @Id
    private String pharmacyId;
    private String pharmacyName;
    private String licenseNumber;
    private String contactPhone;
    private String contactEmail;
    private String ownerId;
    private String verificationStatus = "PENDING"; // PENDING, VERIFIED, REJECTED
    private address address;

    public pharmacy() {
    }

    public pharmacy(String pharmacyName, String licenseNumber, String contactPhone,
                    String contactEmail, String ownerId, String verificationStatus, address address) {
        this.pharmacyName = pharmacyName;
        this.licenseNumber = licenseNumber;
        this.contactPhone = contactPhone;
        this.contactEmail = contactEmail;
        this.ownerId = ownerId;
        this.verificationStatus = verificationStatus;
        this.address = address;
    }

    public String getPharmacyId() {
        return pharmacyId;
    }

    public void setPharmacyId(String pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public String getPharmacyName() {
        return pharmacyName;
    }

    public void setPharmacyName(String pharmacyName) {
        this.pharmacyName = pharmacyName;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    public String getContactPhone() {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone) {
        this.contactPhone = contactPhone;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String contactEmail) {
        this.contactEmail = contactEmail;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(String ownerId) {
        this.ownerId = ownerId;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

    public address getAddress() {
        return address;
    }

    public void setAddress(address address) {
        this.address = address;
    }
}