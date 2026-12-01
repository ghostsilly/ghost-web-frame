package com.ghost.frame.modules.menu.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuErrorCode;
import com.ghost.frame.modules.menu.mapper.MenuMapper;
import com.ghost.frame.modules.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * 菜单服务实现。
 *
 * @author 34592
 */
@Service
@RequiredArgsConstructor
public class MenuServiceImpl extends ServiceImpl<MenuMapper, Menu> implements MenuService {
  
  private final MenuMapper menuMapper;
  
  /**
   * 分页查询菜单。
   *
   * @param pageNum 页码
   * @param pageSize 每页大小
   * @param menuName 菜单名称
   * @return 菜单分页结果
   */
  @Override
  public PageResult<Menu> pageMenu(Long pageNum, Long pageSize, String menuName) {
    Page<Menu> menuPage = new Page<>(pageNum, pageSize);
    return PageResult.of(menuMapper.selectPageMenu(menuPage, menuName));
  }

  /**
   * 添加菜单。
   *
   * @param menu 菜单
   */
  @Override
  public void saveMenu(Menu menu) {
    if (menu == null) {
      throw new IllegalArgumentException(MenuErrorCode.MENU_NOT_FOUND.getMessage());
    }
    if (StrUtil.isEmpty(menu.getName())){
      throw new IllegalArgumentException(MenuErrorCode.MENU_NAME_EMPTY.getMessage());
    }
    if (ObjectUtil.isEmpty(menu.getType())){
      throw new IllegalArgumentException(MenuErrorCode.MENU_TYPE_EMPTY.getMessage());
    }
    if (ObjectUtil.isEmpty(menu.getStatus())){
      throw new IllegalArgumentException(MenuErrorCode.MENU_STATUS_EMPTY.getMessage());
    }
    
    Menu menuByName = menuMapper.selectByName(menu.getName(), menu.getParentId());
    
    if (ObjectUtil.isNotEmpty(menuByName)){
      throw new IllegalArgumentException(MenuErrorCode.MENU_NAME_EXIST.getMessage());
    }
    
    menuMapper.insert(menu);
  }
}
