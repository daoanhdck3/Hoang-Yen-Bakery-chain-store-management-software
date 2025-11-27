package com.example.hoangyenbakery.service;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.Product;
import com.example.hoangyenbakery.entity.dto.request.ImportProductFromPlan;
import com.example.hoangyenbakery.entity.dto.request.RequestSendProduct;
import com.example.hoangyenbakery.entity.dto.response.ServiceResult;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface WareHouseHQService {
    /**
     * tạo đơn gửi manager về số lượng bánh thực tế bên production bàn giao
     * */
    ServiceResult<Applications> getProductFromProduction(ImportProductFromPlan importProductFromPlan);

    /**
     * tạo yêu cầu vận chuyển đến các chi nhánh
     * */
    ServiceResult<Applications> requestSendProduct(Long branchId, RequestSendProduct requestSendProduct);

    ServiceResult<List<Product>> getProductSend(Long sendId);
}
