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
import com.ghost.frame.modules.menu.vo.ApiResourceVO;
import com.ghost.frame.modules.menu.vo.MenuApisVO;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMenuMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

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
