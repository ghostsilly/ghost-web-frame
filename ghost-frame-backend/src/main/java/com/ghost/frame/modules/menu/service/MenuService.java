package com.ghost.frame.modules.menu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ghost.frame.modules.menu.dto.MenuBindingApiDTO;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.vo.MenuApisVO;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.vo.CurrentUserMenuVO;

import java.util.List;

/**
 * 菜单服务。
 *
 * @author 34592
 */
public interface MenuService extends IService<Menu> {
  /**
   * 分页查询菜单。
   *
   * @param menuName 菜单名称
   * @return 菜单分页结果
   */
  List<Menu> listMenu(String menuName);

  /**
   * 查出当前用户可见菜单。超级管理员返回全部启用菜单。
   * 其他人按启用角色授权，并补齐祖先目录。
   *
   * @param userId 当前用户
   * @param userRole 账号类型
   * @return 可见菜单树，根节点在顶层
   */
  List<CurrentUserMenuVO> listVisibleMenus(Long userId, UserRole userRole);

  /**
   * 添加菜单。
   *
   * @param menu 菜单
   */
  void saveMenu(Menu menu);

  /**
   * 根据 ID 删除菜单。
   *
   * @param id ID
   */
  void deleteById(Long id);

  /**
   * 更新菜单。
   *
   * @param menu 菜单
   */
  void updateMenu(Menu menu);

  /**
   * 根据菜单 ID 获取功能列表。
   *
   * @param id 菜单 ID
   * @return 功能列表
   */
  MenuApisVO getMenuApis(Long id);

  /**
   * 绑定接口。
   *
   * @param dto 绑定接口DTO
   */
  void bindApi(MenuBindingApiDTO dto);

  /**
   * 解绑接口。
   *
   * @param dto 解绑接口DTO
   */
  String unbindApi(MenuBindingApiDTO dto);
}
