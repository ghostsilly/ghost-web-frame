package com.ghost.frame.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import com.ghost.frame.modules.common.entity.Response;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * 接口权限过滤器。放在 JWT 过滤器之后：先确认是谁，再确认能不能调。
 *
 * @author 34592
 */
@Component
@RequiredArgsConstructor
public class ApiPermissionFilter extends OncePerRequestFilter {

  private final ApiPermissionService apiPermissionService;

  private final ObjectMapper objectMapper;

  /**
   * 统一前缀，例如 /ghost。不加 final，避免 @Value 进不了构造器。
   */
  @Value("${api}")
  private String apiPrefix;

  /**
   * 过滤器逻辑。
   *
   * @param request 当前请求
   * @param response 当前响应
   * @param filterChain 后续过滤器
   */
  @Override
  protected void doFilterInternal(
      @NonNull HttpServletRequest request,
      @NonNull HttpServletResponse response,
      @NonNull FilterChain filterChain
  ) throws ServletException, IOException {
    String requestPath = request.getRequestURI();
    // 文档页等不在 /ghost 下，不走接口资源校验
    if (!requestPath.startsWith(apiPrefix)) {
      filterChain.doFilter(request, response);
      return;
    }
    if (isAnonymousPath(requestPath) || isPreflight(request)) {
      filterChain.doFilter(request, response);
      return;
    }
    Long userId = currentUserId();
    // 没有登录态时交给后面的 401，这里不重复做登录校验
    if (userId == null) {
      filterChain.doFilter(request, response);
      return;
    }
    // /me、/logout 只要求已登录，否则没角色的人连自己的信息都拿不到
    if (isLoginOnlyPath(requestPath)) {
      filterChain.doFilter(request, response);
      return;
    }
    BaseErrorCode denyCode = apiPermissionService.check(
        userId, request.getMethod(), requestPath
    );
    if (denyCode != null) {
      writeDeny(response, denyCode);
      return;
    }
    filterChain.doFilter(request, response);
  }

  /**
   * 登录、注册、刷新不需要登录态，也不做接口授权。
   *
   * @param requestPath 请求路径
   * @return 是否匿名接口
   */
  boolean isAnonymousPath(String requestPath) {
    return requestPath.equals(apiPrefix + "/auth/login")
        || requestPath.equals(apiPrefix + "/auth/register")
        || requestPath.equals(apiPrefix + "/auth/refresh");
  }

  /**
   * 已登录即可访问的接口。
   *
   * @param requestPath 请求路径
   * @return 是否只需登录
   */
  boolean isLoginOnlyPath(String requestPath) {
    return requestPath.equals(apiPrefix + "/auth/me")
        || requestPath.equals(apiPrefix + "/auth/logout");
  }

  /**
   * CORS 预检没有业务身份，直接放行。
   *
   * @param request 当前请求
   * @return 是否预检
   */
  private boolean isPreflight(HttpServletRequest request) {
    return "OPTIONS".equalsIgnoreCase(request.getMethod());
  }

  /**
   * 从登录态取出 userId。JWT 过滤器把 principal 写成了用户 ID。
   *
   * @return 当前用户 ID，未登录时为 null
   */
  private Long currentUserId() {
    Authentication authentication =
        SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || authentication.getPrincipal() == null) {
      return null;
    }
    Object principal = authentication.getPrincipal();
    if (principal instanceof Long userId) {
      return userId;
    }
    try {
      return Long.valueOf(principal.toString());
    } catch (NumberFormatException expected) {
      return null;
    }
  }

  /**
   * 直接写统一 JSON，HTTP 状态与业务码一致。
   *
   * @param response 当前响应
   * @param errorCode 拒绝原因
   */
  private void writeDeny(HttpServletResponse response, BaseErrorCode errorCode)
      throws IOException {
    response.setStatus(errorCode.getCode());
    response.setCharacterEncoding(StandardCharsets.UTF_8.name());
    response.setContentType(MediaType.APPLICATION_JSON_VALUE);
    objectMapper.writeValue(
        response.getWriter(),
        Response.error(errorCode.getCode(), errorCode.getMessage())
    );
  }
}
