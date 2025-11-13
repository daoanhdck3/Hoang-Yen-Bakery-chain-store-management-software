package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class CreateRecipeReq {
    private String name;
    private Integer batchSize;
    private String productCode;
    private List<CreateRecipeSubReq> subReqs;
}
