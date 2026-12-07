package com.ghost.frame.modules.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.menu.entity.MenuApi;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 菜单与接口资源关联 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface MenuApiMapper extends BaseMapper<MenuApi> {
  
  /**
   * 根据菜单ID列表查询菜单。
   *
   * @param menuId 菜单ID
   * @return 菜单列表
   */
  List<MenuApi> selectByMenuIdList(Long menuId);

  /**
   * 根据菜单ID和接口ID查询菜单与接口资源关联。
   *
   * @param menuId 菜单ID
   * @param apiId  接口ID
   * @return 菜单与接口资源关联
   */
  int selectMenuIdApiIdCount(Long menuId, Long apiId);

  /**
   * 根据菜单ID和接口ID删除菜单与接口资源关联。
   *
   * @param menuId 菜单ID
   * @param apiId  接口ID
   */
  void deleteByMenuIdApiId(Long menuId, Long apiId);
}
