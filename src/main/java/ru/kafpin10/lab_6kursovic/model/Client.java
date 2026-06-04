package ru.kafpin10.lab_6kursovic.model;



import java.time.LocalDateTime;


public class Client {
    private Long clientId;
    private String clientType;
    private String fullName;
    private String companyName;
    private String inn;
    private String phone;
    private String email;
    private String address;
    private String contactPerson;
    private LocalDateTime createdAt;
    private String createdBy;



    public Client(Long clientId, String clientType, String fullName, String companyName,
                  String inn, String phone, String email, String address,
                  String contactPerson, LocalDateTime createdAt, String createdBy) {
        this.clientId = clientId;
        this.clientType = clientType;
        this.fullName = fullName;
        this.companyName = companyName;
        this.inn = inn;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.contactPerson = contactPerson;
        this.createdAt = createdAt;
        this.createdBy = createdBy;
    }


    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }

    public String getClientType() { return clientType; }
    public void setClientType(String clientType) { this.clientType = clientType; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public String getInn() { return inn; }
    public void setInn(String inn) { this.inn = inn; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getContactPerson() { return contactPerson; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    @Override
    public String toString() {
        return fullName != null ? fullName : companyName;
    }
}
