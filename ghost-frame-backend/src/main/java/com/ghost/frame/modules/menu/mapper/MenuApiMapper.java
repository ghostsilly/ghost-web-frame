package com.ghost.frame.modules.menu.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ghost.frame.modules.menu.entity.MenuApi;
import org.apache.ibatis.annotations.Mapper;

/**
 * 菜单与接口资源关联 Mapper。
 *
 * @author 34592
 */
@Mapper
public interface MenuApiMapper extends BaseMapper<MenuApi> {
}
