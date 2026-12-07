package com.ghost.frame.modules.menu.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "菜单绑定接口DTO")
public class MenuBindingApiDTO {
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
   * 接口ID
   */
  @Schema(description = "接口ID")
  private Long apiId;
  /**
   * 接口路径
   */
  @Schema(description = "接口路径")
  private String path;
  /**
   * 接口方法
   */
  @Schema(description = "接口方法")
  private String method;
  
}
