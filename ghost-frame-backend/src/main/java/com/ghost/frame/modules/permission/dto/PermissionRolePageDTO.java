package com.ghost.frame.modules.permission.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "权限角色分页查询参数")
public class PermissionRolePageDTO {
  
  /**
   * 当前页码
   */
  @Schema(description = "当前页码")
  private Long pageNum = 1L;
  
  /**
   * 每页大小
   */
  @Schema(description = "每页大小")
  private Long pageSize = 10L;
  
  /**
   * 角色名称
   */
  @Schema(description = "角色名称")
  private String roleName;
}
