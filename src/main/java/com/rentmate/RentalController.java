package com.rentmate;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@RestController
@RequestMapping("/api")
public class RentalController {
    private final ItemRepository items;
    private final RentalRepository rentals;
    public RentalController(ItemRepository items, RentalRepository rentals) { this.items=items; this.rentals=rentals; }

    @GetMapping("/items") List<RentalItem> browse(@RequestParam(required=false) String q, @RequestParam(required=false) String category,
                                                   @RequestParam(required=false) String location, @RequestParam(required=false) Double maxPrice,
                                                   @RequestParam(required=false) String start, @RequestParam(required=false) String end) {
        if ((start == null) != (end == null)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Provide both start and end dates");
        LocalDate startDate = start == null ? null : parseDate(start);
        LocalDate endDate = end == null ? null : parseDate(end);
        if (startDate != null && endDate.isBefore(startDate)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"End date must be on or after start date");
        List<RentalRequest> approvedRentals = startDate == null ? List.of() : rentals.findAll();
        return items.findByAvailableTrueOrderByIdDesc().stream().filter(i -> category==null || category.isBlank() || i.category.equalsIgnoreCase(category))
          .filter(i -> q==null || q.isBlank() || (i.title+" "+i.description+" "+i.category).toLowerCase().contains(q.toLowerCase()))
          .filter(i -> location==null || location.isBlank() || i.location.toLowerCase().contains(location.toLowerCase()))
          .filter(i -> maxPrice==null || i.pricePerDay<=maxPrice)
          .filter(i -> startDate == null || approvedRentals.stream().noneMatch(r -> r.itemId.equals(i.id) && r.status.equals("APPROVED") && !r.endDate.isBefore(startDate) && !r.startDate.isAfter(endDate)))
          .toList();
    }
    @PostMapping("/items") @ResponseStatus(HttpStatus.CREATED) RentalItem createItem(@RequestBody RentalItem item) {
        if (item.title == null || item.title.isBlank() || item.category == null || item.category.isBlank()
                || item.description == null || item.description.isBlank() || item.location == null || item.location.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Title, category, description, and location are required");
        }
        if (!Double.isFinite(item.pricePerDay) || item.pricePerDay <= 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Daily price must be greater than zero");
        item.id=null; if(item.owner==null || item.owner.isBlank()) item.owner="You"; item.available=true;
        return items.save(item);
    }
    @GetMapping("/rentals") List<RentalRequest> history(@RequestParam(required=false) String user) {
        return user==null || user.isBlank() ? rentals.findAllByOrderByIdDesc() : rentals.findByRenterIgnoreCaseOrOwnerIgnoreCaseOrderByIdDesc(user,user);
    }
    @PostMapping("/items/{id}/requests") @ResponseStatus(HttpStatus.CREATED)
    RentalRequest request(@PathVariable Long id,@RequestBody RequestInput input) {
        RentalItem item=items.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Item not found"));
        if(input.startDate()==null || input.endDate()==null || input.endDate().isBefore(input.startDate()) || input.startDate().isBefore(LocalDate.now())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Choose rental dates from today onward");
        if(!item.available) throw new ResponseStatusException(HttpStatus.CONFLICT,"This item is currently unavailable");
        boolean conflict=rentals.findAll().stream().anyMatch(r->r.itemId.equals(id) && r.status.equals("APPROVED") && !r.endDate.isBefore(input.startDate()) && !r.startDate.isAfter(input.endDate()));
        if(conflict) throw new ResponseStatusException(HttpStatus.CONFLICT,"Those dates are already booked");
        RentalRequest r=new RentalRequest();r.itemId=id;r.itemTitle=item.title;r.renter=input.renter()==null||input.renter().isBlank()?"Guest":input.renter();r.owner=item.owner;
        r.startDate=input.startDate();r.endDate=input.endDate();r.total=(ChronoUnit.DAYS.between(r.startDate,r.endDate)+1)*item.pricePerDay;return rentals.save(r);
    }
    @PatchMapping("/rentals/{id}/decision") RentalRequest decision(@PathVariable Long id,@RequestParam String value) {
        RentalRequest r=get(id);if(!r.status.equals("PENDING")) throw new ResponseStatusException(HttpStatus.CONFLICT,"Request has already been reviewed");
        if(!List.of("APPROVED","DECLINED").contains(value.toUpperCase())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Decision must be APPROVED or DECLINED");
        if(value.equalsIgnoreCase("APPROVED") && rentals.findAll().stream().anyMatch(other->!other.id.equals(r.id) && other.itemId.equals(r.itemId) && other.status.equals("APPROVED") && !other.endDate.isBefore(r.startDate) && !other.startDate.isAfter(r.endDate))) throw new ResponseStatusException(HttpStatus.CONFLICT,"Those dates are already booked");
        r.status=value.toUpperCase();return rentals.save(r);
    }
    @PatchMapping("/rentals/{id}/return") RentalRequest returnUpdate(@PathVariable Long id,@RequestParam String value) {
        RentalRequest r=get(id);if(!r.status.equals("APPROVED")) throw new ResponseStatusException(HttpStatus.CONFLICT,"Only approved rentals can be return tracked");
        String nextStatus = switch (r.returnStatus) {
            case "NOT_STARTED" -> "PICKED_UP";
            case "PICKED_UP" -> "RETURN_REQUESTED";
            case "RETURN_REQUESTED" -> "RETURNED";
            default -> throw new ResponseStatusException(HttpStatus.CONFLICT,"This rental has already been returned");
        };
        if(!nextStatus.equalsIgnoreCase(value)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Return steps must be completed in order");
        r.returnStatus=value.toUpperCase();return rentals.save(r);
    }
    private RentalRequest get(Long id){return rentals.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Rental not found"));}
    private LocalDate parseDate(String value) {
        try { return LocalDate.parse(value); }
        catch (RuntimeException ex) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dates must use YYYY-MM-DD format"); }
    }
}
