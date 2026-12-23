package com.ghost.frame.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ghost.frame.security.enums.PermissionErrorCode;
import jakarta.servlet.FilterChain;
import java.util.Collections;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

/**
 * 权限过滤器单测，不连库。
 */
@ExtendWith(MockitoExtension.class)
class ApiPermissionFilterTest {

  @Mock
  private ApiPermissionService apiPermissionService;

  @Mock
  private FilterChain filterChain;

  private ApiPermissionFilter apiPermissionFilter;

  /**
   * 每个用例前准备过滤器和 /ghost 前缀。
   */
  @BeforeEach
  void setUp() {
    apiPermissionFilter = new ApiPermissionFilter(
        apiPermissionService, new ObjectMapper()
    );
    ReflectionTestUtils.setField(apiPermissionFilter, "apiPrefix", "/ghost");
  }

  /**
   * 清掉登录态，避免用例互相影响。
   */
  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  /**
   * /me 已登录即可，不查接口授权。
   */
  @Test
  void meSkipGrant() throws Exception {
    loginAs(1L);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/ghost/auth/me");
    MockHttpServletResponse response = new MockHttpServletResponse();
    apiPermissionFilter.doFilter(request, response, filterChain);
    verify(apiPermissionService, never()).check(any(), any(), any());
    verify(filterChain).doFilter(request, response);
  }

  /**
   * /logout 已登录即可，不查接口授权。
   */
  @Test
  void logoutSkipGrant() throws Exception {
    loginAs(1L);
    MockHttpServletRequest request =
        new MockHttpServletRequest("POST", "/ghost/auth/logout");
    MockHttpServletResponse response = new MockHttpServletResponse();
    apiPermissionFilter.doFilter(request, response, filterChain);
    verify(apiPermissionService, never()).check(any(), any(), any());
    verify(filterChain).doFilter(request, response);
  }

  /**
   * 未匹配资源时写出 404，提示接口不可用。
   */
  @Test
  void unmatchedWrites404() throws Exception {
    loginAs(1L);
    when(apiPermissionService.check(eq(1L), eq("GET"), eq("/ghost/unknown")))
        .thenReturn(PermissionErrorCode.API_UNAVAILABLE_UNMATCHED);
    MockHttpServletRequest request = new MockHttpServletRequest("GET", "/ghost/unknown");
    MockHttpServletResponse response = new MockHttpServletResponse();
    apiPermissionFilter.doFilter(request, response, filterChain);
    assertEquals(404, response.getStatus());
    assertTrue(response.getContentAsString().contains("接口不可用"));
    assertTrue(response.getContentAsString().contains("404"));
    verify(filterChain, never()).doFilter(request, response);
  }

  /**
   * 资源已移除时写出 410，提示仍是接口不可用。
   */
  @Test
  void removedWrites410() throws Exception {
    loginAs(1L);
    when(apiPermissionService.check(eq(1L), eq("GET"), eq("/ghost/user/page")))
        .thenReturn(PermissionErrorCode.API_UNAVAILABLE_REMOVED);
    MockHttpServletRequest request =
        new MockHttpServletRequest("GET", "/ghost/user/page");
    MockHttpServletResponse response = new MockHttpServletResponse();
    apiPermissionFilter.doFilter(request, response, filterChain);
    assertEquals(410, response.getStatus());
    assertTrue(response.getContentAsString().contains("接口不可用"));
    assertTrue(response.getContentAsString().contains("410"));
    verify(filterChain, never()).doFilter(request, response);
  }

  private void loginAs(Long userId) {
    UsernamePasswordAuthenticationToken authentication =
        new UsernamePasswordAuthenticationToken(
            userId, null, Collections.emptyList()
        );
    SecurityContextHolder.getContext().setAuthentication(authentication);
  }
}
