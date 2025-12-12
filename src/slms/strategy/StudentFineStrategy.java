package slms.strategy;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class StudentFineStrategy implements FineStrategy {
    @Override
    public double calculateFine(LocalDate dueDate, LocalDate returnDate) {
        if (returnDate.isAfter(dueDate)) {
            long days = ChronoUnit.DAYS.between(dueDate, returnDate);
            return days * 50.0;
        }
        return 0.0;
    }
}
