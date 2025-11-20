package com.example.ecommerce_be.config;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;
import org.springframework.boot.web.servlet.ServletContextInitializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.ecommerce_be.security.CustomAuthenticationFilter;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.multipart.support.StandardServletMultipartResolver;

import java.io.IOException;
import java.time.Duration;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public RestTemplate restTemplate(RestTemplateBuilder builder) {
        return builder
                .setConnectTimeout(Duration.ofSeconds(10)) // Set connection timeout
                .setReadTimeout(Duration.ofSeconds(10))    // Set read timeout
                .build();
    }
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http

                .csrf(AbstractHttpConfigurer::disable)

                .addFilterBefore(customAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html").permitAll()
                        .requestMatchers(
                                "/ws/**",
                                "/api/**"

                        ).permitAll()
                        .requestMatchers(
                                "/api/admin/profile",
                                "/api/admin/upload",
                                "/api/users/**",
                                "/api/stocks/**",
                                "/api/service/products/**",
                                "/api/service/brands/**",
                                "/api/service/orders/**").hasAnyAuthority("ADMIN", "STAFF")
                        .requestMatchers("/api/admin/**").hasAuthority("ADMIN")



                        .requestMatchers("/api/payments/momo/**").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/api/service/products/**",
                                "/api/service/brands",
                                "/api/service/categories/**",
                                "/api/service/subcategories/**"
                                ).permitAll()
                        .requestMatchers("/api/auth/**").permitAll()


                        .anyRequest().authenticated()
                       
                ) .cors(Customizer.withDefaults())

        ;

        return http.build();
    }
    @Bean
    public ServletContextInitializer cookieCustomizer() {
        return servletContext -> {
            SessionCookieConfig sessionCookieConfig = servletContext.getSessionCookieConfig();

            sessionCookieConfig.setHttpOnly(true);        
        };
    }
    @Value("${google.client.id}")
    private String clientId;

    @Bean
    public NetHttpTransport netHttpTransport() {
        return new NetHttpTransport();
    }

    @Bean
    public GsonFactory gsonFactory() {
        return GsonFactory.getDefaultInstance();
    }

    @Bean
    public GoogleIdTokenVerifier googleIdTokenVerifier(NetHttpTransport transport, GsonFactory factory) {
        return new GoogleIdTokenVerifier.Builder(transport, factory)
                .setAudience(Collections.singletonList(clientId))
                .build();
    }
    @Bean
    public CustomAuthenticationFilter customAuthenticationFilter() {
        return new CustomAuthenticationFilter();
    }
    @Bean
    public MultipartResolver multipartResolver() {
        return new StandardServletMultipartResolver();
    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }



    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "https://fashion-baki-admin.vercel.app/",
                "https://bakishop-one.vercel.app",
                "http://localhost:5000",
                "http://localhost:4000","https://fashion-baki.vercel.app/"
        ));
        config.setAllowedMethods(List.of("GET", "POST", "PATCH","PUT", "DELETE", "OPTIONS"));
        config.setExposedHeaders(List.of("Set-Cookie")); 
        config.setAllowedHeaders(List.of("*")); // new
        config.setAllowCredentials(true);
        config.setMaxAge(3600L); // new

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
    @Bean
    public ServletContextInitializer servletContextInitializer() {
        return servletContext -> {
            servletContext.getSessionCookieConfig().setHttpOnly(false);// Allows JavaScript access to cookies turn to true
            servletContext.getSessionCookieConfig().setSecure(true); // Requires HTTPS
            // servletContext.getSessionCookieConfig().setSameSite("Lax"); // Not available in standard API
        };
    }


}