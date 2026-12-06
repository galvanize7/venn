package ca.venn.hometask.repository;

import ca.venn.hometask.model.FundsEntity;
import ca.venn.hometask.model.FundLoadId;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface FundLoadRepository extends JpaRepository<FundsEntity, FundLoadId> {
    List<FundsEntity> findByIdCustomerIdAndWeekStartDateAndAcceptedTrue(
            String customerId, LocalDate weekStartDate
    );
}