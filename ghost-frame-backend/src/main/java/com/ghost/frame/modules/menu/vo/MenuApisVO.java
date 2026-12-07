package com.ghost.frame.modules.menu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Schema(description = "菜单API列表VO")
@AllArgsConstructor
@NoArgsConstructor
public class MenuApisVO {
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
   * 菜单绑定的API列表
   */
  @Schema(description = "菜单绑定的API列表")
  private List<ApiResourceVO> menuBindingApis;
  /**
   * 菜单未绑定的API列表
   */
  @Schema(description = "菜单未绑定的API列表")
  private List<ApiResourceVO> menuNotBindingApis;
}
