package com.rentmate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RentalRepository extends JpaRepository<RentalRequest,Long> {
    List<RentalRequest> findAllByOrderByIdDesc();
    List<RentalRequest> findByRenterIgnoreCaseOrOwnerIgnoreCaseOrderByIdDesc(String renter,String owner);
}
