package com.example.pawpet;


import java.util.HashMap;
import java.util.Map;

public class Pets {
    String age, breed, gender, petname, type, sidenote, petpicture;
    int ageofpet;

    private Map<String, Medication> rabies; // Map to store rabies vaccine records
    private Map<String, Medication> dhlp;  // Map to store dhlp vaccine records
    private Map<String, Medication> parvo; // Map to store parvo vaccine records
    private Map<String, Medication> deworming; // Map to store deworming records
    private Map<String, Medication> catflu; // Map to store catflu records
    private Map<String, Medication> othermedication; // Map to store other medication records


    public Pets() {
        rabies = new HashMap<>();
        dhlp = new HashMap<>();
        parvo = new HashMap<>();
        deworming = new HashMap<>();
        catflu = new HashMap<>();
        othermedication = new HashMap<>();
    }

    public Pets(String Petname, String Age, String Type, String Breed, String Gender, String Sidenote, String PetPicture, int Ageofpet) {
        this.petname = Petname;
        this.age = Age;
        this.type = Type;
        this.breed = Breed;
        this.gender = Gender;
        this.sidenote = Sidenote;
        this.petpicture = PetPicture;
        this.ageofpet = Ageofpet;

        // Initialize medication maps
        rabies = new HashMap<>();
        dhlp = new HashMap<>();
        parvo = new HashMap<>();
        deworming = new HashMap<>();
        catflu = new HashMap<>();
        othermedication = new HashMap<>();

    }



    public String getAge() {
        return age;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getBreed() {
        return breed;
    }

    public void setBreed(String breed) {
        this.breed = breed;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPetname() {
        return petname;
    }

    public void setPetname(String petname) {
        this.petname = petname;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSidenote() {
        return sidenote;
    }

    public void setSidenote(String sidenote) {
        this.sidenote = sidenote;
    }

    public String getPetpicture() {
        return petpicture;
    }

    public void setPetpicture(String petpicture) {
        this.petpicture = petpicture;
    }

    public int getAgeofpet() {
        return ageofpet;
    }

    public void setAgeofpet(int ageofpet) {
        this.ageofpet = ageofpet;
    }

    // Getters and setters for rabies, dhlp, parvo, deworming, othermedication
    public Map<String, Medication> getRabies() {
        return rabies;
    }

    public void setRabies(Map<String, Medication> rabies) {
        this.rabies = rabies;
    }

    public Map<String, Medication> getDhlp() {
        return dhlp;
    }

    public void setDhlp(Map<String, Medication> dhlp) {
        this.dhlp = dhlp;
    }

    public Map<String, Medication> getParvo() {
        return parvo;
    }

    public void setParvo(Map<String, Medication> parvo) {
        this.parvo = parvo;
    }

    public Map<String, Medication> getDeworming() {
        return deworming;
    }

    public void setDeworming(Map<String, Medication> deworming) {
        this.deworming = deworming;
    }

    public Map<String, Medication> getCatflu() {
        return catflu;
    }

    public void setCatflu(Map<String, Medication> catflu) {
        this.catflu = catflu;
    }

    public Map<String, Medication> getOthermedication() {
        return othermedication;
    }

    public void setOthermedication(Map<String, Medication> othermedication) {
        this.othermedication = othermedication;
    }
}
