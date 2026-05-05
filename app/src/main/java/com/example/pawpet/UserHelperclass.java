package com.example.pawpet;


import java.util.Date;

public class UserHelperclass {
    String usernamecreate, emailcreate, fname, lname, phoneno, profilepicture;
     String dateofbirth;
     String userid;
     String role;



    public UserHelperclass() {
    }

    public UserHelperclass(String username, String email, String firstname, String lastname, String dateofbirth, String phoneno, String profilepicture, String userid,String role
 ){
        this.usernamecreate = username;
        this.emailcreate = email;
        this.fname = firstname;
        this.lname = lastname;
        this.dateofbirth = dateofbirth;
        this.phoneno = phoneno;
        this.profilepicture = profilepicture;
        this.userid = userid;
        this.role= role;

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

    public String getUserid() {
        return userid;
    }

    public void setUserid(String userid) {
        this.userid = userid;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}
