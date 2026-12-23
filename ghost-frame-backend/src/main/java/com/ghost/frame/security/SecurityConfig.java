package com.ghost.frame.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.modules.common.entity.Response;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * Spring Security 配置类。
 *
 * @author 34592
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

  @Value("${allowed-origin}")
  private String allowedOrigin;

  /**
   * 统一前缀，例如 /ghost。放行路径按此前缀写死，避免 /* 放行任意一级。
   */
  @Value("${api}")
  private String apiPrefix;

  private final JwtAuthenticationFilter jwtAuthenticationFilter;

  private final ApiPermissionFilter apiPermissionFilter;

  private final ObjectMapper objectMapper;

  /**
   * 配置安全过滤器链。
   *
   * @param http Http安全配置
   * @return 安全过滤器链
   * @throws Exception 如果配置过程中发生异常
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .cors(Customizer.withDefaults())
        .sessionManagement(sm ->
            sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(auth -> auth
            // 只放行统一前缀下的登录、注册、刷新，以及文档页
            .requestMatchers(
                apiPrefix + "/auth/register",
                apiPrefix + "/auth/login",
                apiPrefix + "/auth/refresh",
                "/doc.html",
                "/v3/api-docs/**",
                "/swagger-resources/**",
                "/webjars/**"
            )
            .permitAll()
            .anyRequest().authenticated()
        )
        .exceptionHandling(ex ->
            ex.authenticationEntryPoint((request, response, authException) -> {
              response.setStatus(401);
              response.setCharacterEncoding(StandardCharsets.UTF_8.name());
              response.setContentType(MediaType.APPLICATION_JSON_VALUE);
              objectMapper.writeValue(response.getWriter(),
                  Response.error(
                      ErrorCode.UNAUTHORIZED.getCode(),
                      ErrorCode.UNAUTHORIZED.getMessage()
                  )
              );
            })
        )
        .addFilterBefore(
            jwtAuthenticationFilter,
            UsernamePasswordAuthenticationFilter.class
        )
        // 先确认登录，再确认这个人能不能调当前接口
        .addFilterAfter(
            apiPermissionFilter,
            JwtAuthenticationFilter.class
        );
    return http.build();
  }

  /**
   * 关掉容器对权限过滤器的自动注册，避免它跑到 JWT 过滤器前面。
   *
   * @param filter 接口权限过滤器
   * @return 已禁用的注册信息
   */
  @Bean
  public FilterRegistrationBean<ApiPermissionFilter> apiPermissionFilterRegistration(
      ApiPermissionFilter filter
  ) {
    FilterRegistrationBean<ApiPermissionFilter> registration =
        new FilterRegistrationBean<>(filter);
    registration.setEnabled(false);
    return registration;
  }

  /**
   * 配置密码编码器。
   *
   * @return 密码编码器
   */
  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  /**
   * 配置跨域资源共享。
   *
   * @return 跨域配置源
   */
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    // 允许请求的源
    config.setAllowedOrigins(List.of(allowedOrigin));
    // 允许的请求方法
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    // 允许的请求头
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    // 允许凭证
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
  }
}
