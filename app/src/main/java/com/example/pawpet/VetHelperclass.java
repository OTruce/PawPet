package com.example.pawpet;


import android.location.Location;

import java.util.Date;

public class VetHelperclass {
    String usernamecreate, emailcreate, fname, lname, phoneno, profilepicture, kvbno;
    String vetid;
    String dateofbirth;
     String location;
     String status;
     String role;
     String motto;

    public VetHelperclass() {
    }

    public VetHelperclass(String username, String email, String firstname, String lastname, String kvbno, String dateofbirth, String phoneno,
                          String profilepicture, String location, String vetid, String status, String role, String motto) {
        this.usernamecreate = username;
        this.emailcreate = email;
        this.fname = firstname;
        this.lname = lastname;
        this.kvbno = kvbno;
        this.dateofbirth = dateofbirth;
        this.phoneno = phoneno;
        this.profilepicture = profilepicture;
        this.vetid = vetid;
        this.location = location;
        this.status = status;
        this.role = role;
        this.motto = motto;

    }



    public String getUsername() {
        return usernamecreate;
    }

    public void setUsername(String username) {
        this.usernamecreate = username;
    }

    public String getEmailcreate() {
        return emailcreate;
    }

    public void setEmailcreate(String emailcreate) {
        this.emailcreate = emailcreate;
    }

    public String getFirstname() {
        return fname;
    }

    public void setFirstname(String firstname) {
        this.fname = firstname;
    }

    public String getLastname() {
        return lname;
    }

    public void setLastname(String lastname) {
        this.lname = lastname;
    }

    public String getDateofbirth() {
        return dateofbirth;
    }

    public void setDateofbirth(String dateofbirth) {
        this.dateofbirth = dateofbirth;
    }

    public String getPhoneno() {
        return phoneno;
    }

    public void setPhoneno(String phoneno) {
        this.phoneno = phoneno;
    }

    public String getProfilepicture() {
        return profilepicture;
    }

    public void setProfilepicture(String profilepicture) {
        this.profilepicture = profilepicture;
    }

    public String getKvbno() {
        return kvbno;
    }

    public void setKvbno(String kvbno) {
        this.kvbno = kvbno;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getVetid() {
        return vetid;
    }

    public void setVetid(String vetid) {
        this.vetid = vetid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMotto() {
        return motto;
    }

    public void setMotto(String motto) {
        this.motto = motto;
    }
}
