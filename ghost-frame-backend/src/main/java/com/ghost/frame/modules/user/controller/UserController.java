package com.ghost.frame.modules.user.controller;

import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.user.dto.UserPageDTO;
import com.ghost.frame.modules.user.service.UserService;
import com.ghost.frame.modules.user.vo.UserPageVO;
import com.ghost.frame.modules.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户控制器
 * @author 34592
 */
@RestController
@RequestMapping("${api}/user")
@Tag(name = "用户模块", description = "用户模块的CRUD操作")
@RequiredArgsConstructor
@Slf4j
public class UserController extends BaseController {
  
  private final UserService userService;
  @Operation(summary = "获取用户列表", description = "Query 参数分页查询，不是 JSON Body")
  @GetMapping("/page")
  public Response<PageResult<UserPageVO>> pageUsers(@ParameterObject UserPageDTO dto) {
    log.info("分页查询用户列表，参数：{}", dto);
    return Response.success(userService.pageUsers(dto));
  }
  @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详情")
  @GetMapping("/get/{userId}")
  public Response<UserVO> getUser(@PathVariable Long userId){
    return Response.success(userService.getByUserId(userId));
  }
  
}
