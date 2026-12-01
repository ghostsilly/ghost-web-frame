package com.ghost.frame.modules.permission.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;

/**
 * 权限角色状态。
 *
 * @author 34592
 */
@Getter
@Schema(description = "权限角色状态。JSON 为枚举名。ENABLED 启用，DISABLED 停用")
public enum PermissionRoleStatus {
  ENABLED(1, "启用"),
  DISABLED(0, "停用");

  /**
   * 状态码。
   */
  @EnumValue
  private final Integer code;

  /**
   * 状态描述。
   */
  private final String desc;

  PermissionRoleStatus(Integer code, String desc) {
    this.code = code;
    this.desc = desc;
  }
}
