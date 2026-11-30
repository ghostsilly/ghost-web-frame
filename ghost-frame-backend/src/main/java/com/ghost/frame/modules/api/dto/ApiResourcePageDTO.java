package com.ghost.frame.modules.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * API资源分页查询参数
 * @author 34592
 */
@Data
@Schema(description = "API资源分页查询参数")
public class ApiResourcePageDTO {
  /**
   * 当前页码
   */
  @Schema(description = "当前页码")
  private Long pageNum = 1L;
  /**
   * 每页大小
   */
  @Schema(description = "每页大小")
  private Long pageSize = 20L;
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
  
}
