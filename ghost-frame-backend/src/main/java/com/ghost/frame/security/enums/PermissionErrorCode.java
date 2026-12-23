package com.ghost.frame.security.enums;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 接口权限校验错误码。
 * 未匹配和已移除对前端使用同一句提示，业务码不同，便于日志和调用方区分。
 *
 * @author 34592
 */
@Getter
public enum PermissionErrorCode implements BaseErrorCode {
  /**
   * 已登录，但当前用户没有该接口的授权。
   */
  FORBIDDEN(403, "没有访问该接口的权限"),
  /**
   * 请求没有匹配到任何接口资源。前端提示与已移除相同。
   */
  API_UNAVAILABLE_UNMATCHED(404, "接口不可用"),
  /**
   * 匹配到的接口资源已标记为移除。前端提示与未匹配相同。
   */
  API_UNAVAILABLE_REMOVED(410, "接口不可用");

  private final Integer code;

  private final String message;

  /**
   * 构造接口权限错误码。
   *
   * @param code 业务码
   * @param message 错误说明
   */
  PermissionErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
