package com.example.hoangyenbakery.entity.dto.request;

import lombok.Data;

import java.util.List;

@Data
public class UpdateRecipeReq {
    private String name;
    private Integer batchSize;
    private List<UpdateRecipeSubReq> subReqs;
}
