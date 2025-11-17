package com.example.hoangyenbakery.controller;

import com.example.hoangyenbakery.entity.Applications;
import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.entity.dto.response.PdfFileDto;
import com.example.hoangyenbakery.matrix.ApproveMatrixService;
import com.example.hoangyenbakery.service.UserService;
import com.example.hoangyenbakery.utils.PdfService;
import com.example.hoangyenbakery.utils.jwt.JwtService;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@AllArgsConstructor
public class TestToken {

    private final ApproveMatrixService approveMatrixService;
    private final JwtService jwtService;
    private final UserService userService;
    private final PdfService pdfService;

    @GetMapping("/test")
    public ResponseEntity<String> testToken(){
        return ResponseEntity.ok().body("test");
    }

    @GetMapping("/create")
    public void createApproveRequest(@RequestHeader("Authorization") String authHeader){
        User user = userService.findByUsername(jwtService.extractUsername(authHeader.substring(7)));
        Applications applications = new Applications();
//        approveMatrixService.createRequest(applications,authHeader, ModuleCode.POS);
    }

    @GetMapping("/in")
    public ResponseEntity<byte[]> inBienBan() {
        List<Map<String, Object>> items = List.of(
                Map.of("code", "SP01", "name", "Bánh kem socola", "quantity", 3),
                Map.of("code", "SP02", "name", "Bánh mì ngọt", "quantity", 5)
        );

        Map<String, Object> data = new HashMap<>();
        data.put("date", LocalDate.now().toString());
        data.put("creator", "Nguyễn Văn A");
        data.put("note", "Kiểm hàng buổi sáng");
        data.put("items", items);

        byte[] pdfBytes = pdfService.generateBienBan(data);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("bien-ban.pdf").build());

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/printf/{poId}")
    public ResponseEntity<byte[]> printf(@PathVariable Long poId){
        String fileName = "bien-ban-nhap-nguyen-lieu.pdf";
        byte[] data = pdfService.generatePurchaseOrderPdf(poId,"manh","approve");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDisposition(ContentDisposition.inline().filename("bien-ban-nhap-nguyen-lieu.pdf").build());

        PdfFileDto result = new PdfFileDto(data,fileName);

        return new ResponseEntity<>(data,headers,HttpStatus.OK);
    }
}
