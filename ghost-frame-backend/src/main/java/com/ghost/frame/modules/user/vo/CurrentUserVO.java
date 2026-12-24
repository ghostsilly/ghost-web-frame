package com.ghost.frame.modules.user.vo;

import com.ghost.frame.modules.user.enums.UserRole;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.Data;

/**
 * 当前登录用户信息，含可见菜单。
 *
 * @author 34592
 */
@Data
@Schema(description = "当前登录用户信息，含权限角色和可见菜单")
public class CurrentUserVO {

  /**
   * 主键 id。
   */
  @Schema(description = "主键id")
  private Long id;

  /**
   * 昵称。
   */
  @Schema(description = "昵称")
  private String nickname;

  /**
   * 用户名。
   */
  @Schema(description = "用户名")
  private String username;

  /**
   * 角色。
   */
  @Schema(description = "角色")
  private UserRole role;

  /**
   * 当前用户已绑定且启用的权限角色。
   */
  @Schema(description = "当前用户已绑定且启用的权限角色")
  private List<CurrentUserRoleVO> roleList;

  /**
   * 当前用户可见菜单树，根节点在顶层。
   */
  @Schema(description = "当前用户可见菜单树，根节点在顶层")
  private List<CurrentUserMenuVO> menuList;
}
