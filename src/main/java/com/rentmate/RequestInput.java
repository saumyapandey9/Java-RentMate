package com.rentmate;

import java.time.LocalDate;

public record RequestInput(String renter, LocalDate startDate, LocalDate endDate) {}
