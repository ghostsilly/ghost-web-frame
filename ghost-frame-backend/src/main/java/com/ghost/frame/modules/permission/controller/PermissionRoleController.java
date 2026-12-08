package com.ghost.frame.modules.permission.controller;

import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.controller.BaseController;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.common.entity.Response;
import com.ghost.frame.modules.permission.dto.PermissionRoleAndMenuDTO;
import com.ghost.frame.modules.permission.dto.PermissionRolePageDTO;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import com.ghost.frame.modules.permission.vo.RoleMenuVO;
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
  
  /**
   * 分页查询权限角色。
   *
   * @param permissionRolePageDTO 分页查询参数
   * @return 权限角色分页结果
   */
  @GetMapping("/page")
  @Operation(summary = "分页查询权限角色")
  public Response<PageResult<PermissionRole>> pagePermissionRole(
      @ParameterObject PermissionRolePageDTO permissionRolePageDTO
  ) {
    return Response.success(permissionRoleService.pagePermissionRole(permissionRolePageDTO));
  }
  
  /**
   * 保存权限角色。
   *
   * @param roleAndMenuDTO 权限角色和菜单DTO
   * @return 保存结果
   */
  @PostMapping("/save")
  @Operation(summary = "保存权限角色")
  public Response<String> savePermissionRole(@RequestBody PermissionRoleAndMenuDTO roleAndMenuDTO) {
    if (ObjectUtil.isEmpty(roleAndMenuDTO)){
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    
    if (ObjUtil.isEmpty(roleAndMenuDTO.getRoleId())){
      // 新增权限角色
      return Response.success(permissionRoleService.addPermissionRole(roleAndMenuDTO));
    }
    // 更新权限角色
    return Response.success(permissionRoleService.updatePermissionRole(roleAndMenuDTO));
  }
  
  /**
   * 根据id获取权限角色。
   *
   * @param id id
   * @return 权限角色
   */
  @GetMapping("/getById/{id}")
  @Operation(summary = "根据id获取权限角色")
  public Response<RoleMenuVO> getById(@PathVariable Long id){
    return Response.success(permissionRoleService.getByRole(id));
  }
  
  /**
   * 删除权限角色。
   *
   * @param id id
   * @return 删除结果
   */
  @DeleteMapping("/delete/{id}")
  @Operation(summary = "删除权限角色")
  public Response<String> deleted(@PathVariable Long id){
    return Response.success(permissionRoleService.deletePermissionRole(id));
  }
  
}
