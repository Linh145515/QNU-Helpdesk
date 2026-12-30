package com.qnu.helpdesk.config;

import com.qnu.helpdesk.service.CustomUserDetailsService;
import com.qnu.helpdesk.service.JwtService;

import jakarta.servlet.DispatcherType;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            CustomUserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider(userDetailsService);

        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider
    ) {
        return new ProviderManager(authenticationProvider);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtService jwtService,
            CustomUserDetailsService userDetailsService
    ) throws Exception {

        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(
                        jwtService,
                        userDetailsService
                );

        http
                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // Cho phép xử lý lỗi nội bộ
                        .dispatcherTypeMatchers(DispatcherType.ERROR)
                        .permitAll()

                        // FR-01: Đăng nhập
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/login"
                        )
                        .permitAll()

                        // FR-03: Quản lý người dùng
                        .requestMatchers(
                                "/api/users",
                                "/api/users/**"
                        )
                        .hasRole("MANAGER")

                        // FR-04: Xem danh sách thiết bị
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/devices"
                        )
                        .hasAnyRole(
                                "USER",
                                "TECHNICIAN",
                                "MANAGER"
                        )

                        // FR-04: Quản lý thiết bị
                        .requestMatchers(
                                "/api/devices",
                                "/api/devices/**"
                        )
                        .hasRole("MANAGER")

                        // FR-05: Gửi yêu cầu hỗ trợ
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/requests"
                        )
                        .hasRole("USER")

                        // FR-07: Danh sách nhân viên kỹ thuật
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/requests/technicians"
                        )
                        .hasRole("MANAGER")

                        // FR-07: Phân công xử lý yêu cầu
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/requests/*/assign"
                        )
                        .hasRole("MANAGER")

                        // FR-08: Cập nhật tiến độ xử lý
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/requests/*/status"
                        )
                        .hasRole("TECHNICIAN")

                        // Xem danh sách và lịch sử yêu cầu
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/requests",
                                "/api/requests/*/logs"
                        )
                        .hasAnyRole(
                                "USER",
                                "TECHNICIAN",
                                "MANAGER"
                        )

                        // Chặn các API yêu cầu chưa khai báo
                        .requestMatchers(
                                "/api/requests",
                                "/api/requests/**"
                        )
                        .denyAll()

                        // FR-09, FR-11: Xem danh sách bảo trì
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/maintenances"
                        )
                        .hasAnyRole("MANAGER", "TECHNICIAN")

                        // FR-09: Lập kế hoạch bảo trì
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/maintenances"
                        )
                        .hasRole("MANAGER")

                        // FR-09: Phân công bảo trì
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/maintenances/*/assign"
                        )
                        .hasRole("MANAGER")

                        // FR-11: Tiếp nhận và hoàn thành bảo trì
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/maintenances/*/status"
                        )
                        .hasRole("TECHNICIAN")

                        // FR-09: Cập nhật kế hoạch bảo trì
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/maintenances/*"
                        )
                        .hasRole("MANAGER")

                        // Chặn các API bảo trì chưa khai báo
                        .requestMatchers(
                                "/api/maintenances",
                                "/api/maintenances/**"
                        )
                        .denyAll()

                        // FR-10: Thống kê, báo cáo
                        .requestMatchers(
                                "/api/statistics",
                                "/api/statistics/**"
                        )
                        .hasRole("MANAGER")

                        // Các API còn lại yêu cầu đăng nhập
                        .anyRequest()
                        .authenticated()
                )

                .exceptionHandling(exception -> exception

                        .authenticationEntryPoint(
                                (request, response, authException) ->
                                        response.setStatus(401)
                        )

                        .accessDeniedHandler(
                                (request, response, accessDeniedException) ->
                                        response.setStatus(403)
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                )

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable());

        return http.build();
    }
}