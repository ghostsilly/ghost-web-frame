package com.ghost.frame.modules.permission.vo;

import com.ghost.frame.modules.menu.enums.MenuType;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "绑定菜单VO")
public class BindMenuVO {
  /**
   * 菜单ID
   */
  @Schema(description = "菜单ID")
  private Long id;
  /**
   * 菜单名称
   */
  @Schema(description = "菜单名称")
  private String name;
  /**
   * 菜单类型
   */
  @Schema(description = "菜单类型")
  private MenuType type;
  /**
   * 路由名称
   */
  @Schema(description = "路由名称")
  private String routeName;
  
  
  public static BindMenuVO build(PermissionRoleMenu permissionRoleMenu) {
    BindMenuVO bindMenuVO = new BindMenuVO();
    bindMenuVO.setId(permissionRoleMenu.getMenuId());
    bindMenuVO.setName(permissionRoleMenu.getMenuName());
    bindMenuVO.setType(permissionRoleMenu.getMenuType());
    bindMenuVO.setRouteName(permissionRoleMenu.getRouteName());
    return bindMenuVO;
  }
}
