package com.pharmacy.sharing.service;
import com.pharmacy.sharing.dto.Dtos.CreateRequest;
import com.pharmacy.sharing.model.*;
import com.pharmacy.sharing.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Request lifecycle:  PENDING -> ACCEPTED -> COMPLETED   (stock moves when the transfer is completed)
 *                     PENDING -> REJECTED
 */
@Service @RequiredArgsConstructor
public class SharingService {
    private final StockRequestRepository requests;
    private final StockTransferRepository transfers;
    private final TransferHistoryRepository history;
    private final RemoteClient remote;

    @Transactional
    public StockRequest create(CreateRequest r) {
        if (r.requesterPharmacyId().equals(r.supplierPharmacyId()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A pharmacy cannot send a request to itself");
        remote.requirePharmacy(r.requesterPharmacyId());
        remote.requirePharmacy(r.supplierPharmacyId());
        StockRequest q = new StockRequest();
        q.setRequesterPharmacyId(r.requesterPharmacyId());
        q.setSupplierPharmacyId(r.supplierPharmacyId());
        q.setMedicineId(r.medicineId());
        q.setQuantity(r.quantity());
        q.setType(r.type() == null ? RequestType.MEDICINE_REQUEST : r.type());
        q.setNote(r.note());
        requests.save(q);
        log(q.getId(), null, "CREATED", null, RequestStatus.PENDING.name(), q.getRequesterPharmacyId(), r.note());
        remote.notifyPharmacy(q.getSupplierPharmacyId(), "STOCK_REQUEST", "New stock request",
            "Pharmacy #" + q.getRequesterPharmacyId() + " requested " + q.getQuantity() + " units of medicine #" + q.getMedicineId());
        return q;
    }

    public List<StockRequest> list(Long pharmacyId, RequestStatus status, String direction) {
        return requests.findAll().stream()
            .filter(q -> pharmacyId == null
                || (!"OUTGOING".equalsIgnoreCase(direction) && q.getSupplierPharmacyId().equals(pharmacyId))
                || (!"INCOMING".equalsIgnoreCase(direction) && q.getRequesterPharmacyId().equals(pharmacyId)))
            .filter(q -> status == null || q.getStatus() == status)
            .toList();
    }

    @Transactional
    public StockRequest respond(Long id, boolean accept, String note) {
        StockRequest q = getRequest(id);
        if (q.getStatus() != RequestStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Request is already " + q.getStatus());
        String from = q.getStatus().name();
        q.setStatus(accept ? RequestStatus.ACCEPTED : RequestStatus.REJECTED);
        q.setResponseNote(note);
        q.setUpdatedAt(LocalDateTime.now());
        requests.save(q);
        Long transferId = null;
        if (accept && q.getType() == RequestType.MEDICINE_REQUEST) {
            StockTransfer t = new StockTransfer();
            t.setRequestId(q.getId());
            t.setFromPharmacyId(q.getSupplierPharmacyId());
            t.setToPharmacyId(q.getRequesterPharmacyId());
            t.setMedicineId(q.getMedicineId());
            t.setQuantity(q.getQuantity());
            transfers.save(t);
            transferId = t.getId();
        }
        log(q.getId(), transferId, accept ? "ACCEPTED" : "REJECTED", from, q.getStatus().name(), q.getSupplierPharmacyId(), note);
        remote.notifyPharmacy(q.getRequesterPharmacyId(), accept ? "TRANSFER_ACCEPTED" : "TRANSFER_REJECTED",
            accept ? "Request accepted" : "Request rejected",
            "Pharmacy #" + q.getSupplierPharmacyId() + (accept ? " accepted" : " rejected") + " your request #" + q.getId()
                + (note == null || note.isBlank() ? "" : ": " + note));
        return q;
    }

    /** Moves the stock: takes it from the supplier, adds it to the requester. */
    @Transactional
    public StockTransfer complete(Long transferId) {
        StockTransfer t = transfers.findById(transferId)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Transfer not found"));
        if (t.getStatus() != TransferStatus.PENDING)
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Transfer is already " + t.getStatus());
        remote.adjustStock(t.getFromPharmacyId(), t.getMedicineId(), -t.getQuantity(), "TRANSFER_OUT #" + t.getId());
        try {
            remote.adjustStock(t.getToPharmacyId(), t.getMedicineId(), t.getQuantity(), "TRANSFER_IN #" + t.getId());
        } catch (RuntimeException e) {
            remote.adjustStock(t.getFromPharmacyId(), t.getMedicineId(), t.getQuantity(), "TRANSFER_ROLLBACK #" + t.getId());
            throw e;
        }
        t.setStatus(TransferStatus.COMPLETED);
        t.setCompletedAt(LocalDateTime.now());
        transfers.save(t);
        StockRequest q = getRequest(t.getRequestId());
        q.setStatus(RequestStatus.COMPLETED);
        q.setUpdatedAt(LocalDateTime.now());
        requests.save(q);
        log(q.getId(), t.getId(), "COMPLETED", RequestStatus.ACCEPTED.name(), RequestStatus.COMPLETED.name(), t.getFromPharmacyId(), null);
        String msg = "Transfer #" + t.getId() + " of " + t.getQuantity() + " units of medicine #" + t.getMedicineId() + " is complete";
        remote.notifyPharmacy(t.getToPharmacyId(), "TRANSFER_COMPLETED", "Transfer completed", msg);
        remote.notifyPharmacy(t.getFromPharmacyId(), "TRANSFER_COMPLETED", "Transfer completed", msg);
        return t;
    }

    public List<StockTransfer> transfers(Long pharmacyId, TransferStatus status) {
        return transfers.findAll().stream()
            .filter(t -> pharmacyId == null || t.getFromPharmacyId().equals(pharmacyId) || t.getToPharmacyId().equals(pharmacyId))
            .filter(t -> status == null || t.getStatus() == status)
            .toList();
    }

    public List<TransferHistory> history(Long requestId) {
        return requestId != null ? history.findByRequestIdOrderByCreatedAtAsc(requestId) : history.findAll();
    }

    private StockRequest getRequest(Long id) {
        return requests.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Request not found"));
    }

    private void log(Long requestId, Long transferId, String action, String from, String to, Long actor, String details) {
        TransferHistory h = new TransferHistory();
        h.setRequestId(requestId); h.setTransferId(transferId); h.setAction(action);
        h.setFromStatus(from); h.setToStatus(to); h.setActorPharmacyId(actor); h.setDetails(details);
        history.save(h);
    }
}
