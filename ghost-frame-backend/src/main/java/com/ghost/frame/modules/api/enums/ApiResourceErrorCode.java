package com.ghost.frame.modules.api.enums;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 接口资源模块错误码。
 *
 * @author 34592
 */
@Getter
public enum ApiResourceErrorCode implements BaseErrorCode {
  /**
   * 接口资源不存在。
   */
  API_RESOURCE_NOT_FOUND(404, "接口资源不存在"),
  /**
   * 接口资源已存在。
   */
  API_RESOURCE_EXISTS(400, "接口资源已存在");

  private final Integer code;

  private final String message;

  /**
   * 构造接口资源模块错误码。
   *
   * @param code 业务码
   * @param message 错误说明
   */
  ApiResourceErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
