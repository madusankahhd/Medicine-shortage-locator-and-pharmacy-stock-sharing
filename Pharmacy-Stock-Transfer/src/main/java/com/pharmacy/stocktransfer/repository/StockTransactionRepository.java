
package com.pharmacy.stocktransfer.repository;

import com.pharmacy.stocktransfer.entity.StockTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockTransactionRepository
        extends JpaRepository<StockTransaction, Integer> {

    List<StockTransaction> findByPharmacyId(Integer pharmacyId);

    List<StockTransaction> findByMedicineId(Integer medicineId);

    List<StockTransaction> findByStockId(Integer stockId);

    List<StockTransaction> findByTransferId(Integer transferId);

    List<StockTransaction> findByTransactionType(String transactionType);
}
