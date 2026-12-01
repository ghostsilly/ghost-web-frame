package com.ghost.frame.modules.menu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ghost.frame.modules.common.entity.BaseEntity;
import com.ghost.frame.modules.menu.enums.MenuStatus;
import com.ghost.frame.modules.menu.enums.MenuType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 菜单。
 *
 * @author 34592
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "menu")
@Schema(description = "菜单。含 BaseEntity 公共字段")
public class Menu extends BaseEntity {

  /**
   * 主键。
   */
  @Schema(description = "主键")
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
   * 图标名。
   */
  @Schema(description = "图标名，对应 @element-plus/icons-vue")
  private String icon;

  /**
   * 同级排序，小的在前。
   */
  @Schema(description = "同级排序，小的在前")
  private Integer sortOrder;

  /**
   * 状态。
   */
  @Schema(description = "状态")
  private MenuStatus status;
}
