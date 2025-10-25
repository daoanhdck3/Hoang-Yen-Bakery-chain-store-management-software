package com.example.hoangyenbakery.entity.dto.request.other;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class UpdateMinOfStockForProductReq {
    private List<UpdateMinOfStockSubForProductReq> updateMinOfStockSubReqList;
    private boolean updateAllWarehouse ;
}
