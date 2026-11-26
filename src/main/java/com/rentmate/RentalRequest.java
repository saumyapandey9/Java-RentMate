package com.rentmate;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class RentalRequest {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    public Long itemId;
    public String itemTitle, renter, owner, status="PENDING", returnStatus="NOT_STARTED";
    public LocalDate startDate, endDate;
    public double total;
    public RentalRequest() {}
}
