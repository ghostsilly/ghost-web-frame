package com.ghost.frame.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.ghost.frame.modules.api.entity.ApiResource;
import com.ghost.frame.modules.api.enums.ApiResourceStatus;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * 路径 pattern 匹配单测，不连库。
 */
class ApiResourceMatcherTest {

  private final ApiResourceMatcher matcher = new ApiResourceMatcher();

  /**
   * 字面路径 /ghost/user/get/8 应对上 pattern /ghost/user/get/{userId}。
   */
  @Test
  void matchPathVariable() {
    ApiResource resource = resource(
        1L, "/ghost/user/get/{userId}", "GET", ApiResourceStatus.EXISTS
    );
    ApiResource matched = matcher.match(
        List.of(resource), "GET", "/ghost/user/get/8"
    );
    assertNotNull(matched);
    assertEquals(1L, matched.getId());
  }

  /**
   * 方法不一致时不能当成同一个接口。
   */
  @Test
  void rejectDifferentMethod() {
    ApiResource resource = resource(
        1L, "/ghost/user/page", "GET", ApiResourceStatus.EXISTS
    );
    ApiResource matched = matcher.match(
        List.of(resource), "POST", "/ghost/user/page"
    );
    assertNull(matched);
  }

  /**
   * 资源方法为空串时不限请求方法。
   */
  @Test
  void matchAnyMethodWhenResourceMethodEmpty() {
    ApiResource resource = resource(
        2L, "/ghost/user/page", "", ApiResourceStatus.EXISTS
    );
    ApiResource matched = matcher.match(
        List.of(resource), "GET", "/ghost/user/page"
    );
    assertNotNull(matched);
    assertEquals(2L, matched.getId());
  }

  /**
   * 多条都能匹配时取更具体的 pattern。
   */
  @Test
  void preferMoreSpecificPattern() {
    ApiResource generic = resource(
        1L, "/ghost/user/{id}", "GET", ApiResourceStatus.EXISTS
    );
    ApiResource specific = resource(
        2L, "/ghost/user/page", "GET", ApiResourceStatus.EXISTS
    );
    ApiResource matched = matcher.match(
        List.of(generic, specific), "GET", "/ghost/user/page"
    );
    assertNotNull(matched);
    assertEquals(2L, matched.getId());
  }

  private ApiResource resource(
      Long resourceId,
      String path,
      String method,
      ApiResourceStatus status
  ) {
    ApiResource resource = new ApiResource();
    resource.setId(resourceId);
    resource.setPath(path);
    resource.setMethod(method);
    resource.setStatus(status);
    return resource;
  }
}
