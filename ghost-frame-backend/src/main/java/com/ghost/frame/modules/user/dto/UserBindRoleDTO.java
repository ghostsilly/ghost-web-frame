package com.ghost.frame.modules.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "用户绑定角色DTO")
public class UserBindRoleDTO {
  /**
   * 角色ID
   */
  @Schema(description = "角色ID")
  private Long roleId;
  /**
   * 角色代码
   */
  @Schema(description = "角色代码")
  private String roleCode;
  /**
   * 角色名称
   */
  @Schema(description = "角色名称")
  private String roleName;
}
