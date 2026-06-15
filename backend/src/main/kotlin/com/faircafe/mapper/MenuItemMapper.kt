package com.faircafe.mapper

import com.faircafe.dto.*
import com.faircafe.entity.*
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring", uses = [ModifierMapper::class])
interface MenuItemMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    fun toEntity(request: MenuItemRequest): MenuItem

    @Mapping(target = "categoryId", source = "entity.category.id")
    @Mapping(target = "categoryName", source = "entity.category.name")
    fun toResponse(entity: MenuItem, modifierGroups: List<ModifierGroupResponse> = emptyList()): MenuItemResponse
}

@Mapper(componentModel = "spring")
interface ModifierMapper {

    fun toGroupResponse(group: ModifierGroup): ModifierGroupResponse

    fun toModifierResponse(modifier: Modifier): ModifierResponse
}
