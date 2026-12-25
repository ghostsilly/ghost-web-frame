package com.ghost.frame.modules.user.controller;

import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.user.dto.NewUserDTO;
import com.ghost.frame.modules.user.dto.UserPageDTO;
import com.ghost.frame.modules.user.enums.UserErrorCode;
import com.ghost.frame.modules.user.service.UserService;
import com.ghost.frame.modules.user.vo.UserPageVO;
import com.ghost.frame.modules.user.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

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
  
  /**
   * 获取用户列表
   * @param dto 分页查询参数
   * @return 用户列表
   */
  @Operation(summary = "获取用户列表", description = "Query 参数分页查询，不是 JSON Body")
  @GetMapping("/page")
  public Response<PageResult<UserPageVO>> pageUsers(@ParameterObject UserPageDTO dto) {
    log.info("分页查询用户列表，参数：{}", dto);
    return Response.success(userService.pageUsers(dto));
  }
  
  /**
   * 获取用户详情
   * @param userId 用户ID
   * @return 用户详情
   */
  @Operation(summary = "获取用户详情", description = "根据用户ID获取用户详情，含备注和已绑定权限角色")
  @GetMapping("/get/{userId}")
  public Response<UserVO> getUser(@PathVariable Long userId){
    return Response.success(userService.getByUserId(userId));
  }
  
  /**
   * 添加用户
   * @param newUserDTO 新增用户参数
   * @return 添加结果
   */
  @PostMapping("/add")
  @Operation(summary = "添加用户",
      description = "请求体是 NewUserDTO。nickName、username、role、status 必填，"
          + "username 长度 5 到 20。密码由后端写成 123456。成功时 data 为「新增成功」")
  public Response<String> addUser(@Valid @RequestBody NewUserDTO newUserDTO) {
    return Response.success(userService.addUser(newUserDTO));
  }
  
  /**
   * 更新用户
   * @param newUserDTO 更新用户参数
   * @return 更新结果
   */
  @PutMapping("/update")
  @Operation(summary = "更新用户",
      description = "请求体是 NewUserDTO，必须带 id。nickName、username、role、status 必填，"
          + "username 长度 5 到 20。不改密码。按 userBindRoleDTOList 同步角色。"
          + "成功时 data 为「更新成功」")
  public Response<String> updateUser(@Valid @RequestBody NewUserDTO newUserDTO) {
    return Response.success(userService.updateUser(newUserDTO));
  }

  /**
   * 删除用户
   * @param id 用户 ID
   * @return 删除结果
   */
  @DeleteMapping("/delete/{id}")
  @Operation(
      summary = "删除用户",
      description = "逻辑删除用户，并物理删除其角色关联。不能删除当前登录用户。成功时 data 为「删除成功」"
  )
  public Response<String> deleteUser(@PathVariable Long id) {
    if (id.equals(getUserId())) {
      throw new BusinessException(UserErrorCode.CANNOT_DELETE_SELF);
    }
    return Response.success(userService.deleteUser(id));
  }
  
}
