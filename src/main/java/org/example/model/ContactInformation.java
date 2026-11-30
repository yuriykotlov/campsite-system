package org.example.model;

import org.example.util.StringUtil;

import java.io.Serializable;

public class ContactInformation  implements Serializable {
    String address;
    String phoneNumber;
    String email;

    public ContactInformation(String address, String phoneNumber, String email){
        this.address = StringUtil.resolveIfNullOrEmpty(address, "No address provided.");
        this.phoneNumber = StringUtil.resolveIfNullOrEmpty(phoneNumber, "No phone number provided.");
        this.email = StringUtil.resolveIfNullOrEmpty(email, "No email provided.");
    }

/*
    GETTERS AND SETTERS

    Refuse updating a variable if the input is empty or null,
*/

    public String getAddress(){
        return address;
    }
    public void setAddress(String address){
        if(StringUtil.notNullOrEmpty(address)){
            this.address = address;
        }
    }

    public String getPhoneNumber(){
        return phoneNumber;
    }
    public void setPhoneNumber(String phoneNumber){
        if(StringUtil.notNullOrEmpty(phoneNumber)) {
            this.phoneNumber = phoneNumber;
        }
    }

    public String getEmail(){
        return email;
    }
    public void setEmail(String email){
        if(StringUtil.notNullOrEmpty(email)) {
            this.email = email;
        }
    }
}
