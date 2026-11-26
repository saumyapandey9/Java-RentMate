package com.rentmate;

import jakarta.persistence.*;

@Entity
public class RentalItem {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public String title, category, description, location, owner, image, condition;
    public double pricePerDay;
    public boolean available = true;
    public RentalItem() {}
    RentalItem(String title,String category,String description,String location,String owner,String image,String condition,double price) {
        this.title=title;this.category=category;this.description=description;this.location=location;this.owner=owner;this.image=image;this.condition=condition;this.pricePerDay=price;
    }
}
