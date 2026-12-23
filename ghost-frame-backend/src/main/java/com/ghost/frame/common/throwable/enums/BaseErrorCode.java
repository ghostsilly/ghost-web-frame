package com.ghost.frame.common.throwable.enums;

/**
 * 错误码约定。框架码和各模块错误码都实现它。
 *
 * @author 34592
 */
public interface BaseErrorCode {

  /**
   * 业务码。
   *
   * @return 业务码
   */
  Integer getCode();

  /**
   * 错误说明。
   *
   * @return 错误说明
   */
  String getMessage();
}
