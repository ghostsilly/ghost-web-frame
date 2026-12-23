package com.ghost.frame.modules.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.user.entity.UserPermissionRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户与权限角色关联 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface UserPermissionRoleMapper extends BaseMapper<UserPermissionRole> {
  /**
   * 根据用户ID更新用户名。
   *
   * @param id     用户ID。
   * @param username 用户名。
   */
  void updateByIdUsernames(Long id, String username);
}
