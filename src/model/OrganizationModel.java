package model;

public class OrganizationModel {

    // Attributes
    private int organizationId;
    private int userId;
    private String organizationName;
    private String contactNumber;
    private String address;
    private String verificationStatus;

    // Constructor
    public OrganizationModel(int organizationId, int userId, String organizationName,
            String contactNumber, String address, String verificationStatus) {

        this.organizationId = organizationId;
        this.userId = userId;
        this.organizationName = organizationName;
        this.contactNumber = contactNumber;
        this.address = address;
        this.verificationStatus = verificationStatus;
    }

    public int getOrganizationId() {
        return organizationId;
    }

    public void setOrganizationId(int organizationId) {
        this.organizationId = organizationId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getVerificationStatus() {
        return verificationStatus;
    }

    public void setVerificationStatus(String verificationStatus) {
        this.verificationStatus = verificationStatus;
    }

}
