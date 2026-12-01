package com.ghost.frame.modules.permission.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ghost.frame.modules.common.entity.BaseEntity;
import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 权限角色。与账号类型 UserRole 分开。
 *
 * @author 34592
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "permission_role")
@Schema(description = "权限角色。含 BaseEntity 公共字段")
public class PermissionRole extends BaseEntity {

  /**
   * 主键。
   */
  @Schema(description = "主键")
  private Long id;

  /**
   * 角色名称。
   */
  @Schema(description = "角色名称")
  private String name;

  /**
   * 角色编码。
   */
  @Schema(description = "角色编码")
  private String code;

  /**
   * 状态。
   */
  @Schema(description = "状态")
  private PermissionRoleStatus status;
}
