package com.example.buddyapplication;

import java.io.Serializable;

public class Friend implements Serializable {
    private int id;
    private String name;
    private String gender;
    private String phone;
    private String email;
    private String address1;
    private String address2;
    private String address3;
    private String address4;

    public Friend(int id, String name, String gender, String phone, String email, String address1, String address2, String address3, String address4) {
        this.id = id;
        this.name = name;
        this.gender = gender;
        this.phone = phone;
        this.email = email;
        this.address1 = address1;
        this.address2 = address2;
        this.address3 = address3;
        this.address4 = address4;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getGender() { return gender; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getAddress1() { return address1; }
    public String getAddress2() { return address2; }
    public String getAddress3() { return address3; }
    public String getAddress4() { return address4; }

    public String getDetails() {
        return phone + " | " + email;
    }
}