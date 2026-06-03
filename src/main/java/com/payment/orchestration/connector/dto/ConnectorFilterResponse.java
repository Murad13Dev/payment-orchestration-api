package com.payment.orchestration.connector.dto;

import com.payment.orchestration.connector.entity.ConnectorFilter;
import com.payment.orchestration.connector.enums.ConnectorFilterType;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class ConnectorFilterResponse {

    private UUID               id;
    private ConnectorFilterType filterType;
    private String             filterValue;

    public static ConnectorFilterResponse from(ConnectorFilter f) {
        return ConnectorFilterResponse.builder()
                .id(f.getId())
                .filterType(f.getFilterType())
                .filterValue(f.getFilterValue())
                .build();
    }
}
