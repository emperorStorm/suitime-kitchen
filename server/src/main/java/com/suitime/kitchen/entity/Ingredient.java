package com.suitime.kitchen.entity;

public class Ingredient {

    private String name;
    private String amount;
    private String note;
    private String posterLabel;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAmount() {
        return amount;
    }

    public void setAmount(String amount) {
        this.amount = amount;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getPosterLabel() {
        return posterLabel;
    }

    public void setPosterLabel(String posterLabel) {
        this.posterLabel = posterLabel;
    }
}
