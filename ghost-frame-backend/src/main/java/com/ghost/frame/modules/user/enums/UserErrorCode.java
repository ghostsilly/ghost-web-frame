package com.ghost.frame.modules.user.enums;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 用户模块错误码。
 *
 * @author 34592
 */
@Getter
public enum UserErrorCode implements BaseErrorCode {
  /**
   * 用户名已存在。
   */
  USERNAME_EXISTS(400, "用户名已存在"),
  /**
   * 用户名或密码错误。
   */
  USERNAME_OR_PASSWORD_ERROR(400, "用户名或密码错误"),
  /**
   * 账号已被禁用。
   */
  USER_DISABLED(403, "账号已被禁用"),
  /**
   * 用户不存在。
   */
  USER_NOT_FOUND(404, "用户不存在"),
  /**
   * 昵称已存在。
   */
  NICKNAME_EXISTS(400, "昵称已存在"),
  /**
   * 不能删除当前登录用户。
   */
  CANNOT_DELETE_SELF(400, "不能删除当前登录用户");

  private final Integer code;

  private final String message;

  /**
   * 构造用户模块错误码。
   *
   * @param code 业务码
   * @param message 错误说明
   */
  UserErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
