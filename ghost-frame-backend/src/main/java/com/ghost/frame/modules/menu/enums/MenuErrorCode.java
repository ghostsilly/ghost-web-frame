package com.ghost.frame.modules.menu.enums;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import lombok.Getter;

/**
 * 菜单模块错误码。
 *
 * @author 34592
 */
@Getter
public enum MenuErrorCode implements BaseErrorCode {
  /**
   * 菜单不存在。
   */
  MENU_NOT_FOUND(404, "菜单不存在"),
  /**
   * 菜单名称已存在。
   */
  MENU_NAME_EXIST(400, "菜单名称已存在"),
  /**
   * 菜单类型为空。
   */
  MENU_TYPE_EMPTY(400, "菜单类型为空"),
  /**
   * 菜单状态为空。
   */
  MENU_STATUS_EMPTY(400, "菜单状态为空"),
  /**
   * 菜单与接口已绑定。
   */
  MENU_API_EXIST(400, "菜单API已存在"),
  /**
   * 菜单下存在子菜单。
   */
  MENU_HAS_CHILD(400, "菜单下存在子菜单"),
  /**
   * 菜单名称为空。
   */
  MENU_NAME_EMPTY(400, "菜单名称为空");

  private final Integer code;

  private final String message;

  /**
   * 构造菜单模块错误码。
   *
   * @param code 业务码
   * @param message 错误说明
   */
  MenuErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
