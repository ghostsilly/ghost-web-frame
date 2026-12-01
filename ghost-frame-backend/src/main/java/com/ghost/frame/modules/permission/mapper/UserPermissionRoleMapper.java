package com.ghost.frame.modules.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.permission.entity.UserPermissionRole;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户与权限角色关联 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface UserPermissionRoleMapper extends BaseMapper<UserPermissionRole> {
}
