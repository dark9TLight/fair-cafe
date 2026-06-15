package com.faircafe.repository

import com.faircafe.entity.ModifierGroup
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ModifierGroupRepository : JpaRepository<ModifierGroup, Long>
