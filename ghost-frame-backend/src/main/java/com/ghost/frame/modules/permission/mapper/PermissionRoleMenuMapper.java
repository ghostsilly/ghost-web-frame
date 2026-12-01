package com.ghost.frame.modules.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import org.apache.ibatis.annotations.Mapper;

/**
 * 权限角色与菜单关联 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface PermissionRoleMenuMapper extends BaseMapper<PermissionRoleMenu> {
}
