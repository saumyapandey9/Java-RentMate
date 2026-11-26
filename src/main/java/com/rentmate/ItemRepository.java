package com.rentmate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ItemRepository extends JpaRepository<RentalItem,Long> {
    List<RentalItem> findByAvailableTrueOrderByIdDesc();
    List<RentalItem> findByCategoryIgnoreCaseAndAvailableTrue(String category);
}
