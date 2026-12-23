package com.ghost.frame.modules.permission.enums;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 权限角色模块错误码。
 *
 * @author 34592
 */
@Getter
public enum PermissionRoleErrorCode implements BaseErrorCode {
  /**
   * 权限角色不存在。
   */
  ROLE_NOT_FOUND(404, "权限角色不存在"),
  /**
   * 角色名称已存在。
   */
  ROLE_NAME_EXISTS(400, "角色名称已存在"),
  /**
   * 角色编码已存在。
   */
  ROLE_CODE_EXISTS(400, "角色编码已存在");

  private final Integer code;

  private final String message;

  /**
   * 构造权限角色模块错误码。
   *
   * @param code 业务码
   * @param message 错误说明
   */
  PermissionRoleErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
