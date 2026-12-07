package com.ghost.frame.modules.menu.enums;

import lombok.Getter;

@Getter
public enum MenuErrorCode {
  
  MENU_NOT_FOUND(404, "菜单不存在"),
  
  MENU_NAME_EXIST(400, "菜单名称已存在"),
  
  MENU_TYPE_EMPTY(400, "菜单类型为空"),
  
  MENU_STATUS_EMPTY(400, "菜单状态为空"),
  
  MENU_API_EXIST(400, "菜单API已存在"),
  
  MENU_HAS_CHILD(400, "菜单下存在子菜单"),
  
  MENU_NAME_EMPTY(400, "菜单名称为空");
  
  private final Integer code;
  private final String message;
  
  MenuErrorCode(Integer code, String message) {
    this.code = code;
    this.message = message;
  }
}
