package com.example;

public class Ad {
    public Integer id;
    public Company company;
    public Float price;

    public Ad(Integer id, Company company, Float price) {
        this.id = id;
        this.company = company;
        this.price = price;
    }

    @Override
    public String toString() {
        return "ad id=" + String.valueOf(this.id) + " " + this.company.toString() + " price="
                + String.valueOf(this.price);
    }

}
