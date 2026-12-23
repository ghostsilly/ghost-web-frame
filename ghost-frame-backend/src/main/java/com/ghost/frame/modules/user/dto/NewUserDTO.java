package com.ghost.frame.modules.user.dto;

import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "新增用户DTO")
public class NewUserDTO {
  /**
   * 用户ID
   */
  @Schema(description = "用户ID")
  public Long id;
  /**
   * 昵称
   */
  @Schema(description = "昵称")
  private String nickName;
  /**
   * 用户名
   */
  @Schema(description = "用户名")
  private String username;
  /**
   * 用户角色
   */
  @Schema(description = "用户角色")
  private UserRole role;
  /**
   * 用户状态
   */
  @Schema(description = "用户状态")
  private UserStatus status;
  /**
   * 备注
   */
  @Schema(description = "备注")
  private String remark;
  /**
   * 用户角色列表
   */
  @Schema(description = "用户角色列表")
  private List<UserBindRoleDTO> userBindRoleDTOList;
  
}
