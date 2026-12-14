package com.pharmacy.sharing.repository;
import com.pharmacy.sharing.model.TransferHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TransferHistoryRepository extends JpaRepository<TransferHistory, Long> {
    List<TransferHistory> findByRequestIdOrderByCreatedAtAsc(Long requestId);
}
