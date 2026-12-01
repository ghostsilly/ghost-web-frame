package com.ghost.frame.modules.permission.controller;

import com.ghost.frame.modules.common.controller.BaseController;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 权限角色控制器。
 *
 * @author 34592
 */
@RestController
@RequestMapping("${api}/permission-role")
@Tag(name = "权限角色管理", description = "权限角色")
public class PermissionRoleController extends BaseController {
}
