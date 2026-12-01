package com.ghost.frame.modules.permission.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.service.PermissionRoleService;
import org.springframework.stereotype.Service;

/**
 * 权限角色服务实现。
 *
 * @author 34592
 */
@Service
public class PermissionRoleServiceImpl extends ServiceImpl<PermissionRoleMapper, PermissionRole>
    implements PermissionRoleService {
}
