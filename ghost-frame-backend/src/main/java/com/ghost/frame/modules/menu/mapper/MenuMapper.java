package com.ghost.frame.modules.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuType;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {
  
  List<Menu> selectListMenu(@Param("menuName") String menuName);

  Menu selectByName(String name, Long parentId);

  int selectByParentIdCount(Long id);

  int selectParentIdTypeByNameCount(Long id, Long parentId, MenuType type, String name);
}

