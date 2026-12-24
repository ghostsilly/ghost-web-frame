package com.ghost.frame.modules.menu.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.api.entity.ApiResource;
import com.ghost.frame.modules.api.mapper.ApiResourceMapper;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.menu.dto.MenuBindingApiDTO;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.entity.MenuApi;
import com.ghost.frame.modules.menu.enums.MenuErrorCode;
import com.ghost.frame.modules.menu.mapper.MenuApiMapper;
import com.ghost.frame.modules.menu.mapper.MenuMapper;
import com.ghost.frame.modules.menu.service.MenuService;
import com.ghost.frame.modules.menu.enums.MenuStatus;
import com.ghost.frame.modules.menu.vo.ApiResourceVO;
import com.ghost.frame.modules.menu.vo.MenuApisVO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMenuMapper;
import com.ghost.frame.modules.user.entity.UserPermissionRole;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.mapper.UserPermissionRoleMapper;
import com.ghost.frame.modules.user.vo.CurrentUserMenuVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 菜单服务实现。
 *
 * @author 34592
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {
  
  private final MenuMapper menuMapper;
  
  private final MenuApiMapper menuApiMapper;
  
  private final ApiResourceMapper apiResourceMapper;

  private final PermissionRoleMenuMapper permissionRoleMenuMapper;

  private final PermissionRoleMapper permissionRoleMapper;

  private final UserPermissionRoleMapper userPermissionRoleMapper;
  
  /**
   * 分页查询菜单。
   *
   * @param menuName 菜单名称
   * @return 菜单分页结果
   */
  @Override
  public List<Menu> listMenu(String menuName) {
    return menuMapper.selectListMenu(menuName);
  }

  /**
   * 查出当前用户可见菜单。超级管理员返回全部启用菜单。
   * 其他人按启用角色授权，并补齐祖先目录。
   *
   * @param userId 当前用户
   * @param userRole 账号类型
   * @return 可见菜单树，根节点在顶层
   */
  @Override
  public List<CurrentUserMenuVO> listVisibleMenus(Long userId, UserRole userRole) {
    List<Menu> enabledMenuList = listEnabledMenus();
    if (enabledMenuList.isEmpty()) {
      return List.of();
    }
    if (UserRole.SUPER_ADMIN.equals(userRole)) {
      return toMenuVoList(enabledMenuList);
    }
    Set<Long> grantedIdSet = listGrantedMenuIds(userId);
    if (grantedIdSet.isEmpty()) {
      return List.of();
    }
    Map<Long, Menu> enabledById = indexById(enabledMenuList);
    fillAncestorIds(grantedIdSet, enabledById);
    List<Menu> visibleList = enabledMenuList.stream()
        .filter(menu -> grantedIdSet.contains(menu.getId()))
        .toList();
    return toMenuVoList(visibleList);
  }

  /**
   * 添加菜单。
   *
   * @param menu 菜单
   */
  @Override
  public void saveMenu(Menu menu) {
    if (menu == null) {
      throw new BusinessException(MenuErrorCode.MENU_NOT_FOUND);
    }
    if (StrUtil.isEmpty(menu.getName())) {
      throw new BusinessException(MenuErrorCode.MENU_NAME_EMPTY);
    }
    if (ObjectUtil.isEmpty(menu.getType())) {
      throw new BusinessException(MenuErrorCode.MENU_TYPE_EMPTY);
    }
    if (ObjectUtil.isEmpty(menu.getStatus())) {
      throw new BusinessException(MenuErrorCode.MENU_STATUS_EMPTY);
    }
    log.info("添加菜单请求体内容 ：{}", menu);
    int i = menuMapper.selectParentIdTypeByNameCount(
        null,
        menu.getParentId(),
        menu.getType(),
        menu.getName()
    );
    log.info("同级同类型菜单校验 ：{}", i);
    if (i > 0) {
      throw new BusinessException(MenuErrorCode.MENU_NAME_EXIST);
    }
    log.info("发起菜单添加");
    menuMapper.insert(menu);
  }

  /**
   * 根据 ID 删除菜单。
   *
   * @param id ID
   */
  @Override
  @Transactional
  public void deleteById(Long id) {
    Menu menu = requireMenu(id);
    int count = menuMapper.selectByParentIdCount(menu.getId());
    if (count > 0) {
      throw new BusinessException(MenuErrorCode.MENU_HAS_CHILD);
    }
    LambdaUpdateWrapper<Menu> updateWrapper = new LambdaUpdateWrapper<Menu>()
        .eq(Menu::getId, id)
        .set(Menu::getDeleted, DeleteFlag.DELETED);
    menuMapper.update(null, updateWrapper);
    menuApiMapper.delete(
        new LambdaQueryWrapper<MenuApi>().eq(MenuApi::getMenuId, id)
    );
    permissionRoleMenuMapper.delete(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getMenuId, id)
    );
  }

  /**
   * 修改菜单。
   * 
   * @param menu 菜单
   */
  @Override
  @Transactional
  public void updateMenu(Menu menu) {
    if (ObjectUtil.isEmpty(menu) || ObjectUtil.isEmpty(menu.getId())) {
      throw new BusinessException(MenuErrorCode.MENU_NOT_FOUND);  
    }
    requireMenu(menu.getId());
    int count = menuMapper.selectParentIdTypeByNameCount(
        menu.getId(),
        menu.getParentId(),
        menu.getType(), 
        menu.getName()
    );
    if (count > 0) {
      throw new BusinessException(MenuErrorCode.MENU_NAME_EXIST);
    }
    menuMapper.updateById(menu);
    syncMenuRedundantFields(menuMapper.selectById(menu.getId()));
  }

  /**
   * 根据 ID 获取菜单。
   *
   * @param id ID
   * @return 菜单
   */
  @Override
  public MenuApisVO getMenuApis(Long id) {
    Menu menu = requireMenu(id);
    List<MenuApi> menuApis = menuApiMapper.selectByMenuIdList(id);
    List<ApiResource> apiList =  apiResourceMapper.selectList();

    List<Long> apiIdList = menuApis.stream().map(MenuApi::getApiResourceId).toList();
    
    List<ApiResourceVO> menuBindingApis = new ArrayList<>();
    
    if (ObjectUtil.isNotEmpty(menuApis)) {
      menuBindingApis = apiList.stream()
          .filter(apiResource -> apiIdList.contains(apiResource.getId()))
          .map(apiResource -> new ApiResourceVO(
              apiResource.getId(),
              apiResource.getPath(),
              apiResource.getMethod(),
              apiResource.getModule(),
              apiResource.getSummary()
          )).toList();
    }

    List<ApiResourceVO> menuNotBindingApis = apiList.stream()
        .filter(apiResource -> !apiIdList.contains(apiResource.getId()))
        .map(apiResource -> new ApiResourceVO(
            apiResource.getId(),
            apiResource.getPath(),
            apiResource.getMethod(),
            apiResource.getModule(),
            apiResource.getSummary()
        )).toList();

    return new MenuApisVO(
        menu.getId(), 
        menu.getName(), 
        menuBindingApis, 
        menuNotBindingApis
    );
  }

  /**
   * 绑定菜单和接口。
   *
   * @param dto 绑定菜单和接口请求参数
   */
  @Override
  @Transactional
  public void bindApi(MenuBindingApiDTO dto) {
    requireMenu(dto.getMenuId());
    MenuApi stored = menuApiMapper.selectOne(
        new LambdaQueryWrapper<MenuApi>()
            .eq(MenuApi::getMenuId, dto.getMenuId())
            .eq(MenuApi::getApiResourceId, dto.getApiId())
    );
    if (ObjectUtil.isNotEmpty(stored)
        && DeleteFlag.NOT_DELETED.equals(stored.getDeleted())) {
      throw new BusinessException(MenuErrorCode.MENU_API_EXIST);
    }
    if (ObjectUtil.isNotEmpty(stored)) {
      menuApiMapper.update(
          null,
          new LambdaUpdateWrapper<MenuApi>()
              .eq(MenuApi::getId, stored.getId())
              .set(MenuApi::getMenuName, dto.getMenuName())
              .set(MenuApi::getPath, dto.getPath())
              .set(MenuApi::getMethod, dto.getMethod())
              .set(MenuApi::getDeleted, DeleteFlag.NOT_DELETED)
      );
      return;
    }

    MenuApi menuApi = new MenuApi();
    menuApi.setMenuId(dto.getMenuId());
    menuApi.setMenuName(dto.getMenuName());
    menuApi.setApiResourceId(dto.getApiId());
    menuApi.setPath(dto.getPath());
    menuApi.setMethod(dto.getMethod());
    
    menuApiMapper.insert(menuApi);
  }

  /**
   * 解绑菜单和接口。
   *
   * @param dto 绑定菜单和接口请求参数
   */
  @Override
  public String unbindApi(MenuBindingApiDTO dto) {
    int i = menuApiMapper.selectMenuIdApiIdCount(dto.getMenuId(), dto.getApiId());
    if (i > 0) {
      menuApiMapper.deleteByMenuIdApiId(dto.getMenuId(), dto.getApiId());
      return "解绑成功";
    }
    return "功能接口已解绑";
  }

  /**
   * 查出全部启用且未删除的菜单，按排序和主键升序。
   *
   * @return 启用菜单
   */
  private List<Menu> listEnabledMenus() {
    return menuMapper.selectList(
        new LambdaQueryWrapper<Menu>()
            .eq(Menu::getStatus, MenuStatus.ENABLED)
            .eq(Menu::getDeleted, DeleteFlag.NOT_DELETED)
            .orderByAsc(Menu::getSortOrder)
            .orderByAsc(Menu::getId)
    );
  }

  /**
   * 按用户当前启用角色收集已授权菜单 ID。
   *
   * @param userId 当前用户
   * @return 已授权菜单 ID
   */
  private Set<Long> listGrantedMenuIds(Long userId) {
    List<Long> roleIdList = listEnabledRoleIds(userId);
    if (roleIdList.isEmpty()) {
      return Set.of();
    }
    List<PermissionRoleMenu> bindList = permissionRoleMenuMapper.selectList(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .in(PermissionRoleMenu::getPermissionRoleId, roleIdList)
            .eq(PermissionRoleMenu::getDeleted, DeleteFlag.NOT_DELETED)
    );
    Set<Long> menuIdSet = new HashSet<>();
    for (PermissionRoleMenu bindRow : bindList) {
      menuIdSet.add(bindRow.getMenuId());
    }
    return menuIdSet;
  }

  /**
   * 查出用户当前仍启用的权限角色。
   *
   * @param userId 当前用户
   * @return 启用角色 ID 列表
   */
  private List<Long> listEnabledRoleIds(Long userId) {
    List<UserPermissionRole> bindList = userPermissionRoleMapper.selectList(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getUserId, userId)
            .eq(UserPermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
    );
    if (bindList.isEmpty()) {
      return List.of();
    }
    List<Long> roleIdList = bindList.stream()
        .map(UserPermissionRole::getPermissionRoleId)
        .distinct()
        .toList();
    List<PermissionRole> roleList = permissionRoleMapper.selectList(
        new LambdaQueryWrapper<PermissionRole>()
            .in(PermissionRole::getId, roleIdList)
            .eq(PermissionRole::getStatus, PermissionRoleStatus.ENABLED)
            .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
    );
    return roleList.stream().map(PermissionRole::getId).toList();
  }

  /**
   * 把启用菜单按 ID 做成索引，便于向上补祖先。
   *
   * @param enabledMenuList 启用菜单
   * @return 菜单索引
   */
  private Map<Long, Menu> indexById(List<Menu> enabledMenuList) {
    Map<Long, Menu> enabledById = new HashMap<>();
    for (Menu menu : enabledMenuList) {
      enabledById.put(menu.getId(), menu);
    }
    return enabledById;
  }

  /**
   * 把已授权菜单的启用祖先补进集合，保证侧栏能组成树。
   *
   * @param grantedIdSet 已授权及待补齐的菜单 ID
   * @param enabledById 启用菜单索引
   */
  private void fillAncestorIds(
      Set<Long> grantedIdSet,
      Map<Long, Menu> enabledById
  ) {
    List<Long> pendingIdList = new ArrayList<>(grantedIdSet);
    for (int index = 0; index < pendingIdList.size(); index++) {
      Menu menu = enabledById.get(pendingIdList.get(index));
      if (menu == null || menu.getParentId() == null) {
        continue;
      }
      Long parentId = menu.getParentId();
      if (enabledById.containsKey(parentId) && grantedIdSet.add(parentId)) {
        pendingIdList.add(parentId);
      }
    }
  }

  /**
   * 把菜单实体转成树。父节点不在本次结果里时，该节点作为根。
   *
   * @param menuList 可见菜单
   * @return 根节点列表
   */
  private List<CurrentUserMenuVO> toMenuVoList(List<Menu> menuList) {
    List<CurrentUserMenuVO> nodeList = menuList.stream()
        .map(CurrentUserMenuVO::fromMenu)
        .toList();
    Map<Long, CurrentUserMenuVO> nodeById = new HashMap<>();
    for (CurrentUserMenuVO node : nodeList) {
      nodeById.put(node.getId(), node);
    }
    List<CurrentUserMenuVO> rootList = new ArrayList<>();
    for (CurrentUserMenuVO node : nodeList) {
      CurrentUserMenuVO parent = node.getParentId() == null
          ? null
          : nodeById.get(node.getParentId());
      if (parent == null || parent.getId().equals(node.getId())) {
        rootList.add(node);
        continue;
      }
      parent.getChildren().add(node);
    }
    return rootList;
  }

  /**
   * 取未删除菜单。不存在或已删除时失败。
   *
   * @param id 菜单 ID
   * @return 菜单
   */
  private Menu requireMenu(Long id) {
    Menu menu = menuMapper.selectById(id);
    if (ObjectUtil.isEmpty(menu) || DeleteFlag.DELETED.equals(menu.getDeleted())) {
      throw new BusinessException(MenuErrorCode.MENU_NOT_FOUND);
    }
    return menu;
  }

  /**
   * 菜单名称、类型或路由变化后，同步关联表里的冗余字段。
   *
   * @param menu 更新后的菜单
   */
  private void syncMenuRedundantFields(Menu menu) {
    if (ObjectUtil.isEmpty(menu)) {
      return;
    }
    menuApiMapper.update(
        null,
        new LambdaUpdateWrapper<MenuApi>()
            .eq(MenuApi::getMenuId, menu.getId())
            .set(MenuApi::getMenuName, menu.getName())
    );
    permissionRoleMenuMapper.update(
        null,
        new LambdaUpdateWrapper<PermissionRoleMenu>()
            .eq(PermissionRoleMenu::getMenuId, menu.getId())
            .set(PermissionRoleMenu::getMenuName, menu.getName())
            .set(PermissionRoleMenu::getMenuType, menu.getType())
            .set(PermissionRoleMenu::getRouteName, menu.getRouteName())
    );
  }
}
