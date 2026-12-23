package com.ghost.frame.security;

import com.ghost.frame.modules.api.entity.ApiResource;
import java.util.List;
import org.springframework.http.server.PathContainer;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.pattern.PathPattern;
import org.springframework.web.util.pattern.PathPatternParser;

/**
 * 用 Spring 的路径 pattern 把请求对上 {@code api_resource}。
 * 表里存的是 {@code /ghost/user/get/{userId}} 这种 pattern，
 * 不能拿请求路径做字符串全等。
 *
 * @author 34592
 */
@Component
public class ApiResourceMatcher {

  private final PathPatternParser pathPatternParser = new PathPatternParser();

  /**
   * 在候选资源里找出与当前请求最匹配的一条。
   * 多条都能匹配时取更具体的 pattern；具体程度相同时优先精确方法。
   *
   * @param resourceList 未删除的接口资源，含已移除
   * @param requestMethod 当前请求方法
   * @param requestPath 当前请求路径
   * @return 匹配到的资源，没有则返回 null
   */
  public ApiResource match(
      List<ApiResource> resourceList,
      String requestMethod,
      String requestPath
  ) {
    if (resourceList == null || resourceList.isEmpty()) {
      return null;
    }
    PathContainer pathContainer = PathContainer.parsePath(requestPath);
    ApiResource bestResource = null;
    PathPattern bestPattern = null;
    for (ApiResource resource : resourceList) {
      if (!methodMatches(resource.getMethod(), requestMethod)) {
        continue;
      }
      if (!StringUtils.hasText(resource.getPath())) {
        continue;
      }
      PathPattern pattern = pathPatternParser.parse(resource.getPath());
      if (!pattern.matches(pathContainer)) {
        continue;
      }
      if (isBetterMatch(pattern, resource, bestPattern, bestResource)) {
        bestResource = resource;
        bestPattern = pattern;
      }
    }
    return bestResource;
  }

  /**
   * 资源方法为空串表示不限方法，否则必须与请求方法一致。
   *
   * @param resourceMethod 资源上登记的方法
   * @param requestMethod 当前请求方法
   * @return 方法是否匹配
   */
  boolean methodMatches(String resourceMethod, String requestMethod) {
    if (!StringUtils.hasText(resourceMethod)) {
      return true;
    }
    return resourceMethod.equalsIgnoreCase(requestMethod);
  }

  /**
   * 判断当前候选是否比已选中的更合适。
   *
   * @param pattern 当前 pattern
   * @param resource 当前资源
   * @param bestPattern 已选中的 pattern
   * @param bestResource 已选中的资源
   * @return 当前候选更好时返回 true
   */
  private boolean isBetterMatch(
      PathPattern pattern,
      ApiResource resource,
      PathPattern bestPattern,
      ApiResource bestResource
  ) {
    if (bestPattern == null) {
      return true;
    }
    // PathPattern.compareTo：更具体的返回负数
    int specificity = pattern.compareTo(bestPattern);
    if (specificity < 0) {
      return true;
    }
    if (specificity > 0) {
      return false;
    }
    // 路径一样具体时，精确方法优先于“不限方法”
    boolean currentExact = StringUtils.hasText(resource.getMethod());
    boolean bestExact = StringUtils.hasText(bestResource.getMethod());
    return currentExact && !bestExact;
  }
}
