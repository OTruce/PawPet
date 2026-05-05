package com.example.pawpet;

import java.util.Date;

public class Medication {
    private Date dateAdministered;
    private String medicationName;
    private Date nextDueDate;
    private String KVBnumber;


    public Date getDateAdministered() {
        return dateAdministered;
    }

    public void setDateAdministered(Date dateAdministered) {
        this.dateAdministered = dateAdministered;
    }

    public String getMedicationName() {
        return medicationName;
    }

    public void setMedicationName(String medicationName) {
        this.medicationName = medicationName;
    }

    public Date getNextDueDate() {
        return nextDueDate;
    }

    public void setNextDueDate(Date nextDueDate) {
        this.nextDueDate = nextDueDate;
    }

    public String getKVBnumber() {
        return KVBnumber;
    }

    public void setKVBnumber(String KVBnumber) {
        this.KVBnumber = KVBnumber;
    }
}
