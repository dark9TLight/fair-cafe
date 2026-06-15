package com.faircafe.repository

import com.faircafe.entity.InventoryTransaction
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface InventoryTransactionRepository : JpaRepository<InventoryTransaction, Long>
