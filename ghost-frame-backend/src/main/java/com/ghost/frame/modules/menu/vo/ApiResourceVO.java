package com.ghost.frame.modules.menu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Schema(description = "API资源VO")
@AllArgsConstructor
@NoArgsConstructor
public class ApiResourceVO {
  /**
   * ID
   */
  @Schema(description = "ID")
  private Long id;
  /**
   * 路径
   */
  @Schema(description = "路径")
  private String path;
  /**
   * 方法
   */
  @Schema(description = "方法")
  private String method;
  /**
   * 模块
   */
  @Schema(description = "模块")
  private String module;
  /**
   * Api描述
   */
  @Schema(description = "Api描述")
  private String summary;
}
