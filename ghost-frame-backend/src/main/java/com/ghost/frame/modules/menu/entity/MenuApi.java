package com.ghost.frame.modules.menu.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.ghost.frame.modules.common.entity.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * 菜单与接口资源关联。
 *
 * @author 34592
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = "menu_api")
@Schema(description = "菜单与接口资源关联。path、method、menuName 为冗余字段")
public class MenuApi extends BaseEntity {

  /**
   * 主键。
   */
  @Schema(description = "主键")
  private Long id;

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
   * 接口资源 ID。
   */
  @Schema(description = "接口资源 ID")
  private Long apiResourceId;

  /**
   * 接口路径 pattern，冗余自 api_resource.path。
   */
  @Schema(description = "接口路径 pattern，冗余自 api_resource.path")
  private String path;

  /**
   * HTTP 方法，冗余自 api_resource.method。
   */
  @Schema(description = "HTTP 方法，冗余自 api_resource.method")
  private String method;
}
