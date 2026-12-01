package com.ghost.frame.modules.permission.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ghost.frame.modules.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 用户与权限角色关联。
 *
 * @author 34592
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "user_permission_role")
@Schema(description = "用户与权限角色关联。用户名、角色编码、角色名称为冗余字段")
public class UserPermissionRole extends BaseEntity {

  /**
   * 主键。
   */
  @Schema(description = "主键")
  private Long id;

  /**
   * 用户 ID。
   */
  @Schema(description = "用户 ID")
  private Long userId;

  /**
   * 用户名，冗余自 user.username。
   */
  @Schema(description = "用户名，冗余自 user.username")
  private String username;

  /**
   * 权限角色 ID。
   */
  @Schema(description = "权限角色 ID")
  private Long permissionRoleId;

  /**
   * 角色编码，冗余自 permission_role.code。
   */
  @Schema(description = "角色编码，冗余自 permission_role.code")
  private String roleCode;

  /**
   * 角色名称，冗余自 permission_role.name。
   */
  @Schema(description = "角色名称，冗余自 permission_role.name")
  private String roleName;
}
