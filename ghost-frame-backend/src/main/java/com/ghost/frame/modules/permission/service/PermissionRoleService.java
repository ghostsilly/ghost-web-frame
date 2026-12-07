package com.ghost.frame.modules.permission.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;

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
   * 保存权限角色。
   *
   * @param permissionRole 权限角色
   * @return 保存结果
   */
  String savePermissionRole(PermissionRole permissionRole);
}
