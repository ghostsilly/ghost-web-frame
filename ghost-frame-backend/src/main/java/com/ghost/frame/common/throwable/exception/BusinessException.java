package com.ghost.frame.common.throwable.exception;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 业务异常
 *
 * @author 34592
 */
@Getter
public class BusinessException extends RuntimeException {
  private final Integer code;

  /**
   * 按错误码构造业务异常。
   *
   * @param errorCode 框架或模块错误码
   */
  public BusinessException(BaseErrorCode errorCode) {
    super(errorCode.getMessage());
    this.code = errorCode.getCode();
  }
}
