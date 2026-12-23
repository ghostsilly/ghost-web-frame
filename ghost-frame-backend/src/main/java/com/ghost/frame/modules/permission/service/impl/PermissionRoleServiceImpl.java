package com.ghost.frame.modules.permission.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.permission.dto.PermissionRoleAndMenuDTO;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.dto.RoleBindMenuDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMenuMapper;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import com.ghost.frame.modules.permission.vo.BindMenuVO;
import com.ghost.frame.modules.permission.vo.RoleMenuVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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
  
  private final PermissionRoleMenuMapper permissionRoleMenuMapper;
  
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
   * 新增权限角色。
   *
   * @param roleAndMenuDTO 角色和菜单DTO
   * @return 新增结果
   */
  @Override
  @Transactional
  public String addPermissionRole(PermissionRoleAndMenuDTO roleAndMenuDTO) {
    Long nameCount = this.lambdaQuery()
        .eq(PermissionRole::getName, roleAndMenuDTO.getRoleName())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (nameCount > 0){
      throw new BusinessException(ErrorCode.PARAM_REPEAT);
    }

    Long codeCount = this.lambdaQuery()
        .eq(PermissionRole::getCode, roleAndMenuDTO.getRoleCode())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (codeCount > 0){
      throw new BusinessException(ErrorCode.PARAM_REPEAT);
    }
    PermissionRole permissionRole = new PermissionRole(
        null,
        roleAndMenuDTO.getRoleName(),
        roleAndMenuDTO.getRoleCode(),
        roleAndMenuDTO.getStatus()
    );
    permissionRole.setRemark(roleAndMenuDTO.getRemark());
    permissionRoleMapper.insert(permissionRole);

    List<PermissionRoleMenu> list = roleAndMenuDTO.getRoleBindMenuDTOList()
        .stream().map(roleBindMenuDTO -> new PermissionRoleMenu(
            null, 
            permissionRole.getId(), 
            permissionRole.getCode(), 
            roleBindMenuDTO.getMenuId(), 
            roleBindMenuDTO.getMenuName(), 
            roleBindMenuDTO.getMenuType(), 
            roleBindMenuDTO.getRouteName()
        )).toList();

    permissionRoleMenuMapper.insert(list);
    return "新增成功";
  }

  /**
   * 更新权限角色。
   * 
   * @param roleAndMenuDTO 角色和菜单DTO
   * @return 更新结果
   */
  @Override
  @Transactional
  public String updatePermissionRole(PermissionRoleAndMenuDTO roleAndMenuDTO) {
    Long nameCount = this.lambdaQuery()
        .ne(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .eq(PermissionRole::getName, roleAndMenuDTO.getRoleName())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (nameCount > 0){
      throw new BusinessException(ErrorCode.PARAM_REPEAT);
    }
    
    Long codeCount = this.lambdaQuery()
        .ne(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .eq(PermissionRole::getCode, roleAndMenuDTO.getRoleName())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (codeCount > 0){
      throw new BusinessException(ErrorCode.PARAM_REPEAT);
    }
    
    this.lambdaUpdate()
        .eq(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRoleName()),PermissionRole::getName, roleAndMenuDTO.getRoleName())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRoleCode()),PermissionRole::getCode, roleAndMenuDTO.getRoleCode())
        .set(ObjectUtil.isNotEmpty(roleAndMenuDTO.getStatus()),PermissionRole::getStatus, roleAndMenuDTO.getStatus())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRemark()),PermissionRole::getRemark, roleAndMenuDTO.getRemark())
        .update();

    List<PermissionRoleMenu> roleMenuList = permissionRoleMenuMapper.selectList(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getPermissionRoleId, roleAndMenuDTO.getRoleId())
    );
    
    // 角色信息更新后再按菜单差集同步关联
    syncRoleMenus(roleAndMenuDTO, roleMenuList);

    return "更新成功";
  }

  /**
   * 按菜单差集同步角色菜单。关联行直接物理删除。
   * 请求里没有的删除，两边都有的不更新，请求里多出的新增。
   * 列表为空表示清空该角色的全部菜单。
   *
   * @param roleAndMenuDTO 角色和本次授权菜单
   * @param roleMenuList 该角色当前已有的菜单关联
   */
  private void syncRoleMenus(
      PermissionRoleAndMenuDTO roleAndMenuDTO,
      List<PermissionRoleMenu> roleMenuList
  ) {
    // 本次提交的菜单
    List<RoleBindMenuDTO> incoming = roleAndMenuDTO.getRoleBindMenuDTOList();
    if (incoming == null) {
      incoming = List.of();
    }
    // 按菜单id索引
    Map<Long, RoleBindMenuDTO> incomingByMenuId = new HashMap<>();
    for (RoleBindMenuDTO item : incoming) {
      incomingByMenuId.put(item.getMenuId(), item);
    }
    
    // 待删除的关联id
    List<Long> removeIds = new ArrayList<>();
    // 库里已有的菜单id
    Set<Long> storedMenuIds = new HashSet<>();
    for (PermissionRoleMenu row : roleMenuList) {
      storedMenuIds.add(row.getMenuId());
      // 库里有、本次没提交：物理删除，不改 deleted
      if (!incomingByMenuId.containsKey(row.getMenuId())) {
        removeIds.add(row.getId());
      }
    }
    if (ObjectUtil.isNotEmpty(removeIds)) {
      permissionRoleMenuMapper.deleteByIds(removeIds);
    }
    
    // 需要新增的关联
    List<PermissionRoleMenu> toInsert = new ArrayList<>();
    for (RoleBindMenuDTO item : incomingByMenuId.values()) {
      // 两边都有：关联未变化，不更新
      if (storedMenuIds.contains(item.getMenuId())) {
        continue;
      }
      toInsert.add(new PermissionRoleMenu(
          null,
          roleAndMenuDTO.getRoleId(),
          roleAndMenuDTO.getRoleCode(),
          item.getMenuId(),
          item.getMenuName(),
          item.getMenuType(),
          item.getRouteName()
      ));
    }
    if (!toInsert.isEmpty()) {
      permissionRoleMenuMapper.insert(toInsert);
    }
  }

  /**
   * 根据角色id获取权限角色。
   *
   * @param id 角色id
   * @return 权限角色
   */
  @Override
  public RoleMenuVO getByRole(Long id) {
    PermissionRole permissionRole = permissionRoleMapper.selectById(id);
    if (ObjectUtil.isEmpty(permissionRole)) {
      throw new BusinessException(ErrorCode.PARAM_NOT_EXIST);
    }
    
    List<PermissionRoleMenu> roleMenuList = permissionRoleMenuMapper.selectList(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getPermissionRoleId, id)
    );
    List<BindMenuVO> list = roleMenuList.stream().map(BindMenuVO::build).toList();
    
    return new RoleMenuVO(
        permissionRole.getId(),
        permissionRole.getName(),
        permissionRole.getCode(),
        permissionRole.getStatus(),
        permissionRole.getRemark(),
        list
    );
  }

  /**
   * 删除权限角色。
   *
   * @param id 角色id
   * @return 删除结果
   */
  @Override
  public String deletePermissionRole(Long id) {
    PermissionRole permissionRole = permissionRoleMapper.selectById(id);
    if (ObjectUtil.isNull(permissionRole)) {
      throw new BusinessException(ErrorCode.PARAM_NOT_EXIST);
    }
    permissionRoleMapper.deleteById(id);
    return "删除成功";
  }
}
