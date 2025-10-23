//package com.example.hoangyenbakery.utils.jwt;
//
//import com.example.hoangyenbakery.entity.User;
//import com.example.hoangyenbakery.exception.NoPermissionException;
//import com.example.hoangyenbakery.exception.NotFound;
//import com.example.hoangyenbakery.repository.RolePermissionRepository;
//import com.example.hoangyenbakery.repository.UserRepository;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.context.SecurityContextHolder;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Component;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//
//@Component
//public class PermissionFilter extends OncePerRequestFilter {
//
//    private final RolePermissionRepository rolePermissionRepository;
//    @Autowired
//    private UserRepository userRepository;
//
//    public PermissionFilter(RolePermissionRepository rolePermissionRepository) {
//        this.rolePermissionRepository = rolePermissionRepository;
//    }
//
//    /// TODO: thực hiện filter permission từ context auth lấy ra thông tin và phân quyền
//    /// theo method == bitmarsk trong bảng role permision (Phải chuẩn restful)
//    /// kiểm tra kĩ chỗ lấy ra list role perision
//    @Override
//    protected void doFilterInternal(HttpServletRequest request,
//                                    HttpServletResponse response,
//                                    FilterChain filterChain)
//            throws ServletException, IOException {
//
//        var authentication = SecurityContextHolder.getContext().getAuthentication();
//
//        // Nếu chưa xác thực (chưa có context) thì bỏ qua
//        if (authentication == null || !authentication.isAuthenticated()) {
//            filterChain.doFilter(request, response);
//            return;
//        }
//
//        // Lấy username hoặc userId từ principal
//        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
//        User user = userRepository.findByUsername(userDetails.getUsername()).orElseThrow(() -> new NotFound("Not Found User"));
//
//        String path = request.getRequestURI();
//        String method = request.getMethod();
//
//        // Ví dụ: map quyền từ HTTP method
//        int requiredMask = switch (method) {
//            case "GET" -> 1;     // READ
//            case "POST" -> 2;    // CREATE
//            case "PUT" -> 4;     // UPDATE
//            case "DELETE" -> 8;  // DELETE
//            default -> 0;
//        };
//
//
//        // Lấy role và permission từ DB
//        boolean hasPermission = rolePermissionRepository
//                .findByRole_Id(user.getRoles().stream().findFirst().get().getId())
//                .stream()
//                .anyMatch(rp -> (rp.getPermissionMask() & requiredMask) != 0);
//
//        if (!hasPermission) {
//            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
//            response.getWriter().write("Forbidden: insufficient permission");
//            return;
//        }
//
//        filterChain.doFilter(request, response);
//    }
//}
//
