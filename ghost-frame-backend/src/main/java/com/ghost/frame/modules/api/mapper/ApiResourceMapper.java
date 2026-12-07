package com.ghost.frame.modules.api.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ghost.frame.modules.api.dto.ApiResourcePageDTO;
import com.ghost.frame.modules.api.entity.ApiResource;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * API资源Mapper
 * @author 34592
 */
@Mapper
public interface ApiResourceMapper extends BaseMapper<ApiResource> {
  
  Page<ApiResource> selectPageAll(Page<ApiResource> page,@Param("dto") ApiResourcePageDTO dto);

  List<ApiResource> selectList();
}
