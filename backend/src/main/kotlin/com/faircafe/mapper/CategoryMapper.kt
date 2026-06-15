package com.faircafe.mapper

import com.faircafe.dto.CategoryRequest
import com.faircafe.dto.CategoryResponse
import com.faircafe.entity.Category
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring")
interface CategoryMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    fun toEntity(request: CategoryRequest): Category

    fun toResponse(entity: Category): CategoryResponse
}
