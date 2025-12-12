package com.example.hoangyenbakery.utils.jwt;

import com.example.hoangyenbakery.entity.User;
import com.example.hoangyenbakery.exception.NoPermissionException;
import com.example.hoangyenbakery.exception.NotFound;
import com.example.hoangyenbakery.repository.RolePermissionRepository;
import com.example.hoangyenbakery.repository.UserRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Map;

@Component
public class PermissionFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    public PermissionFilter(JwtService jwtService) {
        this.jwtService = jwtService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        var authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            filterChain.doFilter(request, response);
            return;
        }

        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtService.resolveToken(request); // Hàm trả về token từ header "Authorization"
        if (token == null) {
            filterChain.doFilter(request, response);
            return;
        }

        // Lấy claim
        String roleName = jwtService.getRole(token);
        Map<String, Integer> permissions = jwtService.getPermissions(token); // Map<API path, mask>

        String path = request.getRequestURI();
        String method = request.getMethod();

        int requiredMask = switch (method) {
            case "GET" -> 1;     // READ
            case "POST" -> 2;    // CREATE
            case "PUT" -> 4;     // UPDATE
            case "PATCH" -> 4;     // UPDATE
            case "DELETE" -> 8;  // DELETE
            default -> 0;
        };

        // Lấy permission từ map claim trong JWT
        // Có thể map theo path hoặc role tùy cách bạn lưu trong JWT
        //Integer mask = permissions.getOrDefault(path, 0);

        Integer mask = 0;

        for (Map.Entry<String, Integer> entry : permissions.entrySet()) {
            String permPath = entry.getKey();   // ví dụ: "/admin"

            // Nếu path TRÙNG hoặc LÀ CON CỦA permPath thì match
            boolean match =
                    path.equals(permPath) ||
                            path.startsWith(permPath + "/");

            if (match) {
                mask = entry.getValue();
                break;
            }
        }


        if ((mask & requiredMask) == 0) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json");
            response.setCharacterEncoding("UTF-8");

            String body = """
        {
            "success": false,
            "code": "NO_PERMISSION",
            "message": "Bạn không có quyền truy cập"
        }
        """;
            response.getWriter().write(body);
            response.getWriter().flush();
            return;
        }

        filterChain.doFilter(request, response);
    }
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/auth/login")
                || path.startsWith("/auth/register")
                || path.startsWith("/v3/api-docs")
                || path.startsWith("/swagger");
    }
}

