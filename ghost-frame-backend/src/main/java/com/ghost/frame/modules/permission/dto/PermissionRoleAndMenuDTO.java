package com.ghost.frame.modules.permission.dto;

import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "权限角色和菜单DTO")
public class PermissionRoleAndMenuDTO {
  /**
   * 角色ID
   */
  @Schema(description = "角色ID")
  private Long roleId;
  /**
   * 角色名称
   */
  @Schema(description = "角色名称")
  private String roleName;
  /**
   * 角色编码
   */
  @Schema(description = "角色编码")
  private String roleCode;
  /**
   * 状态
   */
  @Schema(description = "状态")
  private PermissionRoleStatus status;
  /**
   * 备注
   */
  @Schema(description = "备注")
  private String remark;
  
  /**
   * 角色绑定菜单列表
   */
  @Schema(description = "角色绑定菜单列表")
  private List<RoleBindMenuDTO> roleBindMenuDTOList;
}
