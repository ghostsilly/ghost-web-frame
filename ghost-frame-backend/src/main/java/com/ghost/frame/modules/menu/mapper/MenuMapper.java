package com.ghost.frame.modules.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 菜单 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
  Page<Menu> selectPageMenu(Page<Menu> menuPage, @Param("menuName") String menuName);

  Menu selectByName(String name, Long parentId);

  int selectByParentIdCount(Long id);

  int selectParentIdTypeByNameCount(Long parentId, MenuType type, String name);
}

