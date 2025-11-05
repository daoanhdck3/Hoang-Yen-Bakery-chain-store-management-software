package com.example.hoangyenbakery.entity.dto.request;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class SearchDateReq {
    private LocalDate startDate;
    private LocalDate endDate;
}
