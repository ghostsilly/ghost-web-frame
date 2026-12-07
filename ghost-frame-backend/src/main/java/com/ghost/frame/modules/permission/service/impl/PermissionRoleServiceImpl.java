package com.ghost.frame.modules.permission.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 权限角色服务实现。
 *
 * @author 34592
 */
@Service
@RequiredArgsConstructor
public class PermissionRoleServiceImpl 
    extends ServiceImpl<PermissionRoleMapper, PermissionRole>
    implements PermissionRoleService {
  
  private final PermissionRoleMapper permissionRoleMapper;
  
  /**
   * 分页查询权限角色。
   *
   * @param permissionRolePageDTO 分页查询参数
   * @return 权限角色分页结果
   */
  @Override
  public PageResult<PermissionRole> pagePermissionRole(PermissionRolePageDTO permissionRolePageDTO) {
    Page<PermissionRole> permissionRolePage = new Page<>(
        permissionRolePageDTO.getPageNum(), 
        permissionRolePageDTO.getPageSize()
    );
    
    return PageResult.of(permissionRoleMapper.pagePermissionRole(
        permissionRolePage,
        permissionRolePageDTO.getRoleName()
    ));
  }

  /**
   * 保存权限角色。
   *
   * @param permissionRole 权限角色
   * @return 保存结果
   */
  @Override
  public String savePermissionRole(PermissionRole permissionRole) {
    if (ObjectUtil.isEmpty(permissionRole)){
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    int nameCount = permissionRoleMapper.selectNameOrCodeCount(permissionRole.getName(), permissionRole.getCode());
    return "";
  }
}
