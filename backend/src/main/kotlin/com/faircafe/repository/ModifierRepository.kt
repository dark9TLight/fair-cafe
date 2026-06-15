package com.faircafe.repository

import com.faircafe.entity.Modifier
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface ModifierRepository : JpaRepository<Modifier, Long>
