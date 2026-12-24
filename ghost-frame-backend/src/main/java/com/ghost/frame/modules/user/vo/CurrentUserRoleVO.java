package com.ghost.frame.modules.user.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 当前用户已绑定且启用的权限角色。
 *
 * @author 34592
 */
@Data
@Schema(description = "当前用户已绑定且启用的权限角色")
public class CurrentUserRoleVO {

  /**
   * 权限角色 ID。
   */
  @Schema(description = "权限角色 ID")
  private Long roleId;

  /**
   * 角色编码。
   */
  @Schema(description = "角色编码")
  private String roleCode;

  /**
   * 角色名称。
   */
  @Schema(description = "角色名称")
  private String roleName;
}
