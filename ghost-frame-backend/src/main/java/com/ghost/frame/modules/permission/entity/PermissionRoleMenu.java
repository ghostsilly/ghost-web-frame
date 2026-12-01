package com.ghost.frame.modules.permission.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ghost.frame.modules.common.entity.BaseEntity;
import com.ghost.frame.modules.menu.enums.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 权限角色与菜单关联。
 *
 * @author 34592
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "permission_role_menu")
@Schema(description = "权限角色与菜单关联。角色编码、菜单名称、类型、路由名为冗余字段")
public class PermissionRoleMenu extends BaseEntity {

  /**
   * 主键。
   */
  @Schema(description = "主键")
  private Long id;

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
   * 菜单 ID。
   */
  @Schema(description = "菜单 ID")
  private Long menuId;

  /**
   * 菜单名称，冗余自 menu.name。
   */
  @Schema(description = "菜单名称，冗余自 menu.name")
  private String menuName;

  /**
   * 菜单类型，冗余自 menu.type。
   */
  @Schema(description = "菜单类型，冗余自 menu.type")
  private MenuType menuType;

  /**
   * 前端路由 name，冗余自 menu.route_name。
   */
  @Schema(description = "前端路由 name，冗余自 menu.route_name")
  private String routeName;
}
