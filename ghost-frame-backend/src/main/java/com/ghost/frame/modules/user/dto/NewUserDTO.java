package com.ghost.frame.modules.user.dto;

import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
  @NotBlank(message = "昵称不能为空")
  @Schema(description = "昵称")
  private String nickName;
  /**
   * 用户名
   */
  @NotBlank(message = "用户名不能为空")
  @Size(min = 5, max = 20, message = "用户名长度在5到20个字符之间")
  @Schema(description = "用户名，长度 5 到 20")
  private String username;
  /**
   * 用户角色
   */
  @NotNull(message = "账户不能为空")
  @Schema(description = "用户角色")
  private UserRole role;
  /**
   * 用户状态
   */
  @NotNull(message = "状态不能为空")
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
