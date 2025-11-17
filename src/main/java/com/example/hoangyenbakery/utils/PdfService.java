package com.example.hoangyenbakery.utils;

import com.example.hoangyenbakery.entity.*;
import com.example.hoangyenbakery.entity.dto.response.MaterialForProductionDto;
import com.example.hoangyenbakery.exception.InternalServerError;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.matrix.GeneralMatrixService;
import com.example.hoangyenbakery.repository.*;
import lombok.AllArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@AllArgsConstructor
public class PdfService {
    private final TemplateEngine templateEngine;
    private final MaterialForProductionRepository materialForProductionRepository;
    private final ApplicationsRepository applicationsRepository;
    private final ProductionPlanRepository productionPlanRepository;
    private final ProductionPlanDetailRepository productionPlanDetailRepository;
    private final GeneralService generalService;
    private final GeneralMatrixService generalMatrixService;
    private final PurchaseOrderRepository purchaseOrderRepository;
    public final PurchaseOrderItemRepository purchaseItemRepository;

    public byte[] generateBienBan(Map<String, Object> data) {
        Context context = new Context();
        context.setVariables(data);

        String htmlContent = templateEngine.process("bien-ban", context);

        try (ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();

            // ✅ Nạp font DejaVu Sans (hỗ trợ tiếng Việt)
            var fontFile = new ClassPathResource("/fonts/DejaVuSans.ttf");
            builder.useFont(() -> {
                try {
                    return fontFile.getInputStream();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }, "DejaVu Sans");

            // ✅ Gán HTML và font mặc định
            builder.withHtmlContent(htmlContent, null);
            builder.defaultTextDirection(PdfRendererBuilder.TextDirection.LTR);
            builder.useDefaultPageSize(210, 297, PdfRendererBuilder.PageSizeUnits.MM);

            builder.toStream(baos);
            builder.run();

            return baos.toByteArray();
        } catch (IOException e) {
            throw new RuntimeException("Không đọc được file font", e);
        } catch (Exception e) {
            throw new RuntimeException("Lỗi khi sinh PDF", e);
        }
    }

    public byte[] generatePhieuXuatPdf(Applications dto) {
        List<MaterialForProduction> listMaterial = materialForProductionRepository.findByApplicationId(dto.getId());
        Map<String, Object> data = new HashMap<>();
        data.put("tenDoanhNghiep", dto.getCompanyName());
        data.put("diaChi", dto.getAddress());
        data.put("maSoThue", dto.getTaxCode());
        data.put("soPhieu", dto.getReceiptNumber());
        data.put("ngayLap", dto.getCreatedDate());
        data.put("nguoiLap", dto.getCreatedBy());
        data.put("boPhanYeuCau", dto.getRequestingDepartment());
        data.put("khoXuat", dto.getExportWarehouse());
        data.put("khoNhap", dto.getImportWarehouse());
        data.put("lyDoXuatKho", dto.getExportReason());
        data.put("nguoiNhan", dto.getReceiver());
        data.put("nguyenLieuList", listMaterial);
        data.put("tongTien", dto.getTotalAmount());
        data.put("bangChu", dto.getAmountInWords());
        data.put("ghiChuThem", dto.getAdditionalNotes());

        // Dùng Thymeleaf để render HTML
        Context context = new Context();
        context.setVariables(data);
        String html = templateEngine.process("phieu-xuat-nguyen-lieu", context);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();

            // Dùng font hỗ trợ tiếng Việt
            var fontFile = new ClassPathResource("/fonts/DejaVuSans.ttf");
            builder.useFont(() -> {
                try {
                    return fontFile.getInputStream();
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            }, "DejaVu Sans");

            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Error generating PDF", e);
        }
    }

    public byte[] generateProductionPlanPdf(Applications applications, String requester, String approve) {
//        ProductionPlan plan = (ProductionPlan) generalMatrixService.getEntityObject(applications.getId());
        ProductionPlan plan = productionPlanRepository.findByPlanId(applications.getPlanId())
                .orElseThrow(() -> new NotFound("Not found ProductionPlan"));

        List<ProductionPlanDetail> planDetails = productionPlanDetailRepository.findByPlanId(plan.getPlanId());

        List<MaterialForProductionDto> materialList = materialForProductionRepository.findListMaterialForProduction(plan.getPlanId());

        Map<String, Object> data = new HashMap<>();
        data.put("tenDoanhNghiep", "Hoàng Yến Bakery");
        data.put("diaChi", "Hà Nội");
        data.put("maSoThue", "0123456-mã số thuế");
        data.put("maKeHoach", plan.getPlanCode());
        data.put("ngayLap", plan.getPlanDate());
        data.put("caSanXuat", plan.getProductionShift());
        data.put("nguoiLap", generalService.getUserFromId(plan.getCreatedBy()).getDisplayName());

        // Tổng số loại sản phẩm và tổng số lượng
        data.put("tongLoaiSanPham", planDetails.size());
        int totalQuantity = planDetails.stream().mapToInt(ProductionPlanDetail::getQuantity).sum();
        data.put("tongSoLuong", totalQuantity);
        data.put("ghiChuThem", plan.getNote() != null ? plan.getNote() : "");
        data.put("soNgayChuanBi", 1); // ví dụ 1 ngày chuẩn bị
        data.put("yeuCauKhac", "-");

        // Danh sách sản phẩm
        data.put("sanPhamList", planDetails);

        // Danh sách nguyên liệu tiêu hao
        data.put("nguyenLieuTieuHao", materialList);

        //chữ ký xác nhận
        data.put("createdBy", requester);
        data.put("manager", approve);
        data.put("managerWh", approve);


        // Dùng Thymeleaf để render HTML
        Context context = new Context();
        context.setVariables(data);
        String html = templateEngine.process("bien_ban_san_xuat", context);

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();

            // Dùng font hỗ trợ tiếng Việt
            var fontFile = new ClassPathResource("/fonts/DejaVuSans.ttf");
            builder.useFont(() -> {
                try {
                    return fontFile.getInputStream();
                } catch (IOException e) {
                    throw new InternalServerError("Lỗi In");
                }
            }, "DejaVu Sans");

            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new InternalServerError("Lỗi template");
        }
    }

    public byte[] generatePurchaseOrderPdf(Long purchaseOrderId, String requester, String approver) {
        // Lấy purchase order (thay bằng repo/thực thể của bạn)
        PurchaseOrder po = purchaseOrderRepository.findById(purchaseOrderId)
                .orElseThrow(() -> new NotFound("PurchaseOrder not found: " + purchaseOrderId));

        // Lấy danh sách items
        List<PurchaseOrderItem> items = purchaseItemRepository.findAllByPoId(po.getPoId());

        // Tính tổng tiền, tổng số lượng, tổng nhập, tổng thực tế
        double totalAmount = items.stream()
                .mapToDouble(i -> safeDouble(i.getUnitPrice()))
                .sum();

        double totalQtyOrdered = items.stream()
                .mapToDouble(i -> safeDouble(i.getQuantityOrdered()))
                .sum();

        // Chuẩn bị data cho Thymeleaf
        Map<String, Object> data = new HashMap<>();
        data.put("purchaseOrder", po);
        data.put("purchaseItems", items);
        data.put("totalAmount", totalAmount);
        data.put("totalQtyOrdered", totalQtyOrdered);
        data.put("totalQtyReceived", "         ");
        data.put("totalQtyActual", "         ");

        // Một vài thông tin hiển thị (bổ sung)
        data.put("warehouseChecker", generalService.getWHManager().getDisplayName() != null ? generalService.getWHManager().getDisplayName() : "");
        data.put("requester", requester);
        data.put("approver", approver);

        // Render bằng Thymeleaf
        Context context = new Context();
        context.setVariables(data);
        String html = templateEngine.process("bien_ban_nhap_nguyen_lieu", context); // tên file template: purchase_order.html (thư mục templates)

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();

            // Dùng font hỗ trợ tiếng Việt
            var fontFile = new ClassPathResource("/fonts/DejaVuSans.ttf");
            builder.useFont(() -> {
                try {
                    return fontFile.getInputStream();
                } catch (IOException e) {
                    throw new InternalServerError("Lỗi In");
                }
            }, "DejaVu Sans");

            builder.withHtmlContent(html, null);
            builder.toStream(outputStream);
            builder.run();

            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new InternalServerError("Lỗi template");
        }
    }

    // Helper nhỏ để tránh NPE
    private double safeDouble(Number n) {
        return n == null ? 0d : n.doubleValue();
    }

}
