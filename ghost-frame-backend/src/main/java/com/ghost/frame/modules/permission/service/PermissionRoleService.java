package com.ghost.frame.modules.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.permission.dto.PermissionRoleAndMenuDTO;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.vo.RoleMenuVO;

/**
 * 权限角色服务。
 *
 * @author 34592
 */
public interface PermissionRoleService extends IService<PermissionRole> {
  
  /**
   * 分页查询权限角色。
   *
   * @param permissionRolePageDTO 分页查询参数
   * @return 权限角色分页结果
   */
  PageResult<PermissionRole> pagePermissionRole(PermissionRolePageDTO permissionRolePageDTO);

  /**
   * 新增权限角色。
   *
   * @param roleAndMenuDTO 角色和菜单DTO
   * @return 新增结果
   */
  String addPermissionRole(PermissionRoleAndMenuDTO roleAndMenuDTO);

  /**
   * 更新权限角色。
   *
   * @param roleAndMenuDTO 角色和菜单DTO
   * @return 更新结果
   */
  String updatePermissionRole(PermissionRoleAndMenuDTO roleAndMenuDTO);

  /**
   * 根据角色id获取权限角色。
   *
   * @param id 角色id
   * @return 权限角色
   */
  RoleMenuVO getByRole(Long id);

  /**
   * 删除权限角色。
   *
   * @param id 角色id
   * @return 删除结果
   */
  String deletePermissionRole(Long id);
}
