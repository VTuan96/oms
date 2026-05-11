package com.oms.inventory;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InventoryRowRepository extends JpaRepository<InventoryRow, String> {

    List<InventoryRow> findByRecordIdOrderByRowNumberAsc(String recordId);

    List<InventoryRow> findByRecord(InventoryRecord record);

    List<InventoryRow> findByRecordAndStatus(InventoryRecord record, RowStatus status);

    List<InventoryRow> findByRecordIdAndStatus(String recordId, RowStatus status);

    List<InventoryRow> findByRecordIdAndStatusAndIsDeleted(String recordId, RowStatus status, boolean isDeleted);

    List<InventoryRow> findByRecordAndStatusAndIsDeleted(InventoryRecord record, RowStatus status, boolean isDeleted);
}
