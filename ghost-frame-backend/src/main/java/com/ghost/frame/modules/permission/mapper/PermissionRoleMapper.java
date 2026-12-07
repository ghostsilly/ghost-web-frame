package com.ghost.frame.modules.permission.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 权限角色 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface PermissionRoleMapper extends BaseMapper<PermissionRole> {
  
  /**
   * 分页查询权限角色。
   *
   * @param permissionRolePage 权限角色分页参数
   * @param roleName 角色名
   * @return 权限角色分页结果
   */
  IPage<PermissionRole> pagePermissionRole(Page<PermissionRole> permissionRolePage, @Param("roleName") String roleName);

  /**
   * 校验权限角色名是否重复。
   *
   * @param name 权限角色名
   * @param code 权限角色码
   * @return 权限角色名重复数量
   */
  int selectNameOrCodeCount(String name, String code);
}
