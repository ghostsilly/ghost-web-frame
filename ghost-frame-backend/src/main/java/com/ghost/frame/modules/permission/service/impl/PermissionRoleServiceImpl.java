package com.ghost.frame.modules.permission.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.permission.dto.PermissionRoleAndMenuDTO;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.dto.RoleBindMenuDTO;
import com.ghost.frame.modules.permission.enums.PermissionRoleErrorCode;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMenuMapper;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import com.ghost.frame.modules.permission.vo.BindMenuVO;
import com.ghost.frame.modules.permission.vo.RoleMenuVO;
import com.ghost.frame.modules.user.entity.UserPermissionRole;
import com.ghost.frame.modules.user.mapper.UserPermissionRoleMapper;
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

  private final UserPermissionRoleMapper userPermissionRoleMapper;
  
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
    if (nameCount > 0) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_NAME_EXISTS);
    }

    Long codeCount = this.lambdaQuery()
        .eq(PermissionRole::getCode, roleAndMenuDTO.getRoleCode())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (codeCount > 0) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_CODE_EXISTS);
    }
    PermissionRole permissionRole = new PermissionRole(
        null,
        roleAndMenuDTO.getRoleName(),
        roleAndMenuDTO.getRoleCode(),
        roleAndMenuDTO.getStatus()
    );
    permissionRole.setRemark(roleAndMenuDTO.getRemark());
    permissionRoleMapper.insert(permissionRole);

    List<RoleBindMenuDTO> bindMenuDTOList = roleAndMenuDTO.getRoleBindMenuDTOList();
    if (ObjectUtil.isNotEmpty(bindMenuDTOList)) {
      List<PermissionRoleMenu> list = bindMenuDTOList.stream()
          .map(roleBindMenuDTO -> new PermissionRoleMenu(
              null,
              permissionRole.getId(),
              permissionRole.getCode(),
              roleBindMenuDTO.getMenuId(),
              roleBindMenuDTO.getMenuName(),
              roleBindMenuDTO.getMenuType(),
              roleBindMenuDTO.getRouteName()
          )).toList();
      permissionRoleMenuMapper.insert(list);
    }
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
    PermissionRole storedRole = permissionRoleMapper.selectById(roleAndMenuDTO.getRoleId());
    if (ObjectUtil.isEmpty(storedRole)
        || DeleteFlag.DELETED.equals(storedRole.getDeleted())) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_NOT_FOUND);
    }

    Long nameCount = this.lambdaQuery()
        .ne(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .eq(PermissionRole::getName, roleAndMenuDTO.getRoleName())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (nameCount > 0) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_NAME_EXISTS);
    }
    
    Long codeCount = this.lambdaQuery()
        .ne(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .eq(PermissionRole::getCode, roleAndMenuDTO.getRoleCode())
        .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
        .count();
    if (codeCount > 0) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_CODE_EXISTS);
    }
    
    this.lambdaUpdate()
        .eq(PermissionRole::getId, roleAndMenuDTO.getRoleId())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRoleName()),PermissionRole::getName, roleAndMenuDTO.getRoleName())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRoleCode()),PermissionRole::getCode, roleAndMenuDTO.getRoleCode())
        .set(ObjectUtil.isNotEmpty(roleAndMenuDTO.getStatus()),PermissionRole::getStatus, roleAndMenuDTO.getStatus())
        .set(StrUtil.isNotEmpty(roleAndMenuDTO.getRemark()),PermissionRole::getRemark, roleAndMenuDTO.getRemark())
        .update();

    syncRoleRedundantFields(roleAndMenuDTO);

    List<PermissionRoleMenu> roleMenuList = permissionRoleMenuMapper.selectList(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getPermissionRoleId, roleAndMenuDTO.getRoleId())
    );
    
    // 角色信息更新后再按菜单差集同步关联
    syncRoleMenus(roleAndMenuDTO, roleMenuList);

    return "更新成功";
  }

  /**
   * 角色名称或编码变化后，同步关联表里的冗余字段。
   *
   * @param roleAndMenuDTO 本次提交的角色
   */
  private void syncRoleRedundantFields(PermissionRoleAndMenuDTO roleAndMenuDTO) {
    if (StrUtil.isNotEmpty(roleAndMenuDTO.getRoleCode())) {
      permissionRoleMenuMapper.update(
          null,
          new LambdaUpdateWrapper<PermissionRoleMenu>()
              .eq(PermissionRoleMenu::getPermissionRoleId, roleAndMenuDTO.getRoleId())
              .set(PermissionRoleMenu::getRoleCode, roleAndMenuDTO.getRoleCode())
      );
    }
    if (StrUtil.isNotEmpty(roleAndMenuDTO.getRoleCode())
        || StrUtil.isNotEmpty(roleAndMenuDTO.getRoleName())) {
      LambdaUpdateWrapper<UserPermissionRole> userRoleUpdate =
          new LambdaUpdateWrapper<UserPermissionRole>()
              .eq(UserPermissionRole::getPermissionRoleId, roleAndMenuDTO.getRoleId());
      if (StrUtil.isNotEmpty(roleAndMenuDTO.getRoleCode())) {
        userRoleUpdate.set(UserPermissionRole::getRoleCode, roleAndMenuDTO.getRoleCode());
      }
      if (StrUtil.isNotEmpty(roleAndMenuDTO.getRoleName())) {
        userRoleUpdate.set(UserPermissionRole::getRoleName, roleAndMenuDTO.getRoleName());
      }
      userPermissionRoleMapper.update(null, userRoleUpdate);
    }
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
      throw new BusinessException(PermissionRoleErrorCode.ROLE_NOT_FOUND);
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
  @Transactional
  public String deletePermissionRole(Long id) {
    PermissionRole permissionRole = permissionRoleMapper.selectById(id);
    if (ObjectUtil.isNull(permissionRole)) {
      throw new BusinessException(PermissionRoleErrorCode.ROLE_NOT_FOUND);
    }
    permissionRoleMenuMapper.delete(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getPermissionRoleId, id)
    );
    userPermissionRoleMapper.delete(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getPermissionRoleId, id)
    );
    permissionRoleMapper.deleteById(id);
    return "删除成功";
  }
}
