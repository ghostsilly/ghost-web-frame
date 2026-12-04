package com.ghost.frame.modules.menu.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ghost.frame.modules.menu.entity.Menu;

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
}
