package com.ghost.frame.modules.menu.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuErrorCode;
import com.ghost.frame.modules.menu.mapper.MenuMapper;
import com.ghost.frame.modules.menu.service.MenuService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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
    log.info("添加菜单请求体内容 ：{}", menu);
    int i = menuMapper.selectParentIdTypeByNameCount(
        null,
        menu.getParentId(),
        menu.getType(),
        menu.getName()
    );
    log.info("同级同类型菜单校验 ：{}", i);
    if (i > 0){
      throw new IllegalArgumentException(MenuErrorCode.MENU_NAME_EXIST.getMessage());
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
  public void deleteById(Long id) {
    int count = menuMapper.selectByParentIdCount(id);
    if (count > 0){
      throw new IllegalArgumentException(MenuErrorCode.MENU_HAS_CHILD.getMessage());
    }
    LambdaUpdateWrapper<Menu> updateWrapper = new LambdaUpdateWrapper<Menu>()
        .eq(Menu::getId, id)
        .set(Menu::getDeleted, DeleteFlag.DELETED);
    menuMapper.update(null, updateWrapper);
  }

  /**
   * 修改菜单。
   * 
   * @param menu 菜单
   */
  @Override
  public void updateMenu(Menu menu) {
    if (ObjectUtil.isEmpty(menu)){
      throw new IllegalArgumentException(MenuErrorCode.MENU_NOT_FOUND.getMessage());  
    }
    int count = menuMapper.selectParentIdTypeByNameCount(
        menu.getId(),
        menu.getParentId(),
        menu.getType(), 
        menu.getName()
    );
    if (count > 0){
      throw new IllegalArgumentException(MenuErrorCode.MENU_NAME_EXIST.getMessage());
    }
    menuMapper.updateById(menu);
  }
}
