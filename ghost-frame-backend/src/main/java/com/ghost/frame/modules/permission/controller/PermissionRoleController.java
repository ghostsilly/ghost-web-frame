package com.ghost.frame.modules.permission.controller;

import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.*;

/**
 * 权限角色控制器。
 *
 * @author 34592
 */
@RestController
@RequestMapping("${api}/permission-role")
@Tag(name = "权限角色管理", description = "权限角色")
@RequiredArgsConstructor
public class PermissionRoleController extends BaseController {
  
  private final PermissionRoleService permissionRoleService;
  
  @GetMapping("/page")
  @Operation(summary = "分页查询权限角色")
  public Response<PageResult<PermissionRole>> pagePermissionRole(
      @ParameterObject PermissionRolePageDTO permissionRolePageDTO
  ) {
    return Response.success(permissionRoleService.pagePermissionRole(permissionRolePageDTO));
  }
  
  @PostMapping("/save")
  @Operation(summary = "保存权限角色")
  public Response<String> savePermissionRole(@RequestBody PermissionRole permissionRole) {
    return Response.success(permissionRoleService.savePermissionRole(permissionRole));
  }
}
