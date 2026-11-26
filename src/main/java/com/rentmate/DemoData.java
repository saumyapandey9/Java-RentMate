package com.rentmate;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class DemoData implements CommandLineRunner {
    private final ItemRepository items; private final RentalRepository rentals;
    public DemoData(ItemRepository items,RentalRepository rentals){this.items=items;this.rentals=rentals;}
    public void run(String... args) {
        if(items.count()==0) {
            items.save(new RentalItem("Sony A7 III camera","Electronics","A full-frame favorite for shoots, trips, and everything in between.","Brooklyn, NY","Maya Chen","https://images.unsplash.com/photo-1516035069371-29a1b244cc32?auto=format&fit=crop&w=1000&q=85","Like new",42));
            items.save(new RentalItem("Weekend road bike","Bikes","Lightweight aluminum frame with helmet and lock included.","Queens, NY","Leo Rivera","https://images.unsplash.com/photo-1485965120184-e220f721d03e?auto=format&fit=crop&w=1000&q=85","Excellent",28));
            items.save(new RentalItem("DeWalt power drill set","Tools","Cordless drill, two batteries and a complete bit set.","Brooklyn, NY","Jordan Lee","https://images.unsplash.com/photo-1504148455328-c376907d081c?auto=format&fit=crop&w=1000&q=85","Good",16));
            items.save(new RentalItem("Herman Miller chair","Home","Ergonomic studio chair for a focused work-from-home week.","Manhattan, NY","Priya Shah","https://images.unsplash.com/photo-1505843490701-5be5d0bfe952?auto=format&fit=crop&w=1000&q=85","Like new",35));
            items.save(new RentalItem("DJI Mini 3 Pro drone","Electronics","Compact 4K drone, spare props and controller included.","Jersey City, NJ","Alex Kim","https://images.unsplash.com/photo-1473968512647-3e447244af8f?auto=format&fit=crop&w=1000&q=85","Excellent",55));
            items.save(new RentalItem("Acoustic guitar","Music","Warm-sounding Yamaha acoustic, gig bag and tuner included.","Brooklyn, NY","Sam Brooks","https://images.unsplash.com/photo-1510915361894-db8b60106cb1?auto=format&fit=crop&w=1000&q=85","Good",22));
        }
        if(rentals.count()==0){
            RentalRequest approved=new RentalRequest();approved.itemId=3L;approved.itemTitle="DeWalt power drill set";approved.renter="Jamie Park";approved.owner="Jordan Lee";approved.status="APPROVED";approved.startDate=LocalDate.now().minusDays(2);approved.endDate=LocalDate.now().plusDays(2);approved.total=80;approved.returnStatus="PICKED_UP";rentals.save(approved);
            RentalRequest pending=new RentalRequest();pending.itemId=1L;pending.itemTitle="Sony A7 III camera";pending.renter="Sam";pending.owner="Maya Chen";pending.status="PENDING";pending.startDate=LocalDate.now().plusDays(5);pending.endDate=LocalDate.now().plusDays(6);pending.total=84;pending.returnStatus="NOT_STARTED";rentals.save(pending);
        }
    }
}
