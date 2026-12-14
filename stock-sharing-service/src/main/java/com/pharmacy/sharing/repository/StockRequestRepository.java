package com.pharmacy.sharing.repository;
import com.pharmacy.sharing.model.StockRequest;
import org.springframework.data.jpa.repository.JpaRepository;
public interface StockRequestRepository extends JpaRepository<StockRequest, Long> {}
