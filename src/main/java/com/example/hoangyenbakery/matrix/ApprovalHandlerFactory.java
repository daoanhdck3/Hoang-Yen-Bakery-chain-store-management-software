package com.example.hoangyenbakery.matrix;

import com.example.hoangyenbakery.entity.enums.ApprovalBeanName;
import com.example.hoangyenbakery.entity.enums.ModuleCode;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

@Component
public class ApprovalHandlerFactory {
    @Autowired
    private ApplicationContext context;

    public ApprovalActionHandler getHandler(ApprovalBeanName approvalHandlerBeanName) {
        return switch (approvalHandlerBeanName) {
            case PRODUCTION_PLAN_HANDLER -> context.getBean("PRODUCTION_PLAN_HANDLER", ApprovalActionHandler.class);
            case IMPORT_MATERIAL ->  context.getBean("IMPORT_MATERIAL", ApprovalActionHandler.class);
            case PRODUCTION_SUCCESS -> context.getBean("PRODUCTION_SUCCESS", ApprovalActionHandler.class);
            case IMPORT_PRODUCT_FROM_PLAN -> context.getBean("IMPORT_PRODUCT_FROM_PLAN", ApprovalActionHandler.class);
            case REQUEST_EXPORT_PRODUCT -> context.getBean("REQUEST_EXPORT_PRODUCT", ApprovalActionHandler.class);
            case IMPORT_PRODUCT -> context.getBean("IMPORT_PRODUCT", ApprovalActionHandler.class);
            case CREATE_RECIPE -> context.getBean("CREATE_RECIPE", ApprovalActionHandler.class);
            case UPDATE_RECIPE -> context.getBean("UPDATE_RECIPE", ApprovalActionHandler.class);
            default -> null;
        };
    }
}
