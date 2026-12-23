package com.ghost.frame.modules.user.vo;

import com.ghost.frame.modules.user.dto.UserBindRoleDTO;
import com.ghost.frame.modules.user.entity.User;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author 34592
 */
@Data
@Schema(description = "用户信息")
public class UserVO {
  /**
   * 用户ID
   */
  @Schema(description = "用户ID")
  private Long id;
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
   * 角色
   */
  @Schema(description = "角色")
  private UserRole role;
  /**
   * 状态
   */
  @Schema(description = "状态")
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
  /**
   * 更新时间
   */
  @Schema(description = "更新时间")
  private LocalDateTime updateTime;
  /**
   * 更新人
   */
  @Schema(description = "更新人")
  private Long updateBy;

  /**
   * 由用户实体组装详情。角色列表由查询方法另行填入。
   *
   * @param user 用户实体
   * @return 用户详情
   */
  public static UserVO toUserVO(User user) {
    UserVO userVO = new UserVO();
    userVO.setId(user.getId());
    userVO.setNickName(user.getNickname());
    userVO.setUsername(user.getUsername());
    userVO.setRole(user.getRole());
    userVO.setStatus(user.getStatus());
    userVO.setRemark(user.getRemark());
    userVO.setUpdateTime(user.getUpdatedDate());
    userVO.setUpdateBy(user.getUpdatedBy());
    return userVO;
  }
}
