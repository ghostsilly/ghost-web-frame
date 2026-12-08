package com.ghost.frame.modules.permission.dto;

import com.ghost.frame.modules.menu.enums.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "角色绑定菜单DTO")
public class RoleBindMenuDTO {
  /**
   * 菜单ID
   */
  @Schema(description = "菜单ID")
  private Long menuId;
  /**
   * 菜单名称
   */
  @Schema(description = "菜单名称")
  private String menuName;
  /**
   * 菜单类型
   */
  @Schema(description = "菜单类型")
  private MenuType menuType;
  /**
   * 路由名称
   */
  @Schema(description = "路由名称")
  private String routeName;
}
