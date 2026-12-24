package com.ghost.frame.modules.user.vo;

import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import lombok.Data;

/**
 * 当前用户可见菜单。
 *
 * @author 34592
 */
@Data
@Schema(description = "当前用户可见菜单")
public class CurrentUserMenuVO {

  /**
   * 菜单 ID。
   */
  @Schema(description = "菜单 ID")
  private Long id;

  /**
   * 父菜单 ID，空表示根节点。
   */
  @Schema(description = "父菜单 ID，空表示根节点")
  private Long parentId;

  /**
   * 菜单名称。
   */
  @Schema(description = "菜单名称")
  private String name;

  /**
   * 类型。
   */
  @Schema(description = "类型")
  private MenuType type;

  /**
   * 前端路由 name。目录和按钮为空。
   */
  @Schema(description = "前端路由 name，目录和按钮为空")
  private String routeName;

  /**
   * 同级排序，小的在前。
   */
  @Schema(description = "同级排序，小的在前")
  private Integer sortOrder;

  /**
   * 子菜单。
   */
  @Schema(description = "子菜单")
  private List<CurrentUserMenuVO> children = new ArrayList<>();

  /**
   * 由菜单实体转成当前用户菜单。
   *
   * @param menu 菜单
   * @return 当前用户菜单
   */
  public static CurrentUserMenuVO fromMenu(Menu menu) {
    CurrentUserMenuVO menuVO = new CurrentUserMenuVO();
    menuVO.setId(menu.getId());
    menuVO.setParentId(menu.getParentId());
    menuVO.setName(menu.getName());
    menuVO.setType(menu.getType());
    menuVO.setRouteName(menu.getRouteName());
    menuVO.setSortOrder(menu.getSortOrder());
    return menuVO;
  }
}
