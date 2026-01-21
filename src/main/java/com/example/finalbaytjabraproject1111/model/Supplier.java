package com.example.finalbaytjabraproject1111.model;

public class Supplier {
    private int supplierId;
    private String companyName;
    private String contactPerson;
    private String phone;
    private String email;
    private int supplyTypeId;
    private String supplyTypeName;

    public Supplier(int supplierId, String companyName, String contactPerson, String phone, String email,
                    int supplyTypeId, String supplyTypeName) {
        this.supplierId = supplierId;
        this.companyName = companyName;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.supplyTypeId = supplyTypeId;
        this.supplyTypeName = supplyTypeName;
    }

    public Supplier(String companyName, String contactPerson, String phone, String email, int supplyTypeId) {
        this(0, companyName, contactPerson, phone, email, supplyTypeId, null);
    }

    public int getSupplierId() { return supplierId; }
    public String getCompanyName() { return companyName; }
    public String getContactPerson() { return contactPerson; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public int getSupplyTypeId() { return supplyTypeId; }
    public String getSupplyTypeName() { return supplyTypeName; }

    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public void setContactPerson(String contactPerson) { this.contactPerson = contactPerson; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setEmail(String email) { this.email = email; }
    public void setSupplyTypeId(int supplyTypeId) { this.supplyTypeId = supplyTypeId; }
    public void setSupplyTypeName(String supplyTypeName) { this.supplyTypeName = supplyTypeName; }
}
