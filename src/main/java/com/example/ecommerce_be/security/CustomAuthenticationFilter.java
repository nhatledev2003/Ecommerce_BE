
package com.example.ecommerce_be.security;

import com.example.ecommerce_be.model.ERole;
import com.example.ecommerce_be.model.Staff;
import com.example.ecommerce_be.service.StaffService;
import com.example.ecommerce_be.service.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

public class CustomAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private StaffService staffService;
    private static final Logger logger = LoggerFactory.getLogger(CustomAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {


        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }
        response.setHeader("Access-Control-Allow-Credentials", "true"); // new
        System.out.println("=== Request Details ===");
        System.out.println("Method: " + request.getMethod());
        System.out.println("URL: " + request.getRequestURL());
        System.out.println("Headers:");
        Collections.list(request.getHeaderNames())
                .forEach(headerName -> System.out.println("  " + headerName + ": " + request.getHeader(headerName)));

       
        HttpSession session = request.getSession(false);
        logger.debug("Processing request: {}", request.getRequestURI());
        System.out.println("======================== session"+session);

        if (session != null) {
            Long userId = (Long) session.getAttribute("userId");
            String type = (String) session.getAttribute("type");

            if (type == null || type.equals("user")) {
                filterChain.doFilter(request, response);
                return;
            }

            logger.debug("Session found - UserId: {}", userId);

            if (userId != null) {
                Staff staff = staffService.getUserById(userId);
                ERole role = staff.getRole();
                String username = staff.getUsername();


                logger.debug("Setting authentication with role: {}", role);

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        username,
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority(role.name())));

                SecurityContextHolder.getContext().setAuthentication(authentication);
                logger.debug("Authentication set in SecurityContext");
            }
        } else {
            logger.debug("No session found");
        }

        filterChain.doFilter(request, response);
    }
}
