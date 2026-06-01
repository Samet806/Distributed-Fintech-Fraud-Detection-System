package com.fintech.fraud_detection.mapper;


import com.fintech.fraud_detection.dto.TransactionEvent;
import com.fintech.fraud_detection.model.Transaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    TransactionMapper INSTANCE= Mappers.getMapper(TransactionMapper.class);

    @Mapping(target = "status", constant = "PENDING")
    @Mapping(target = "isFraud", constant = "false")
    @Mapping(target = "version", constant = "0L")
    Transaction toEntity(TransactionEvent event);




}
