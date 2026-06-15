package com.faircafe.mapper

import com.faircafe.dto.*
import com.faircafe.entity.*
import org.mapstruct.Mapper
import org.mapstruct.Mapping

@Mapper(componentModel = "spring", uses = [ModifierMapper::class])
interface OrderMapper {

    @Mapping(target = "userId", source = "entity.user.id")
    @Mapping(target = "cashierName", source = "entity.user.fullName")
    @Mapping(target = "customerId", source = "entity.customer.id")
    @Mapping(target = "customerName", source = "entity.customer.name")
    fun toResponse(entity: Order): OrderResponse

    fun toItemResponse(entity: OrderItem): OrderItemResponse

    @Mapping(target = "modifierId", source = "entity.modifier.id")
    fun toModifierResponse(entity: OrderItemModifier): OrderItemModifierResponse
}

@Mapper(componentModel = "spring")
interface PaymentMapper {

    fun toResponse(entity: Payment): PaymentResponse
}
