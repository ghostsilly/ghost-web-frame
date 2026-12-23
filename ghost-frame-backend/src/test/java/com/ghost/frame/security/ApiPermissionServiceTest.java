package com.ghost.frame.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.modules.api.entity.ApiResource;
import com.ghost.frame.modules.api.enums.ApiResourceStatus;
import com.ghost.frame.modules.api.mapper.ApiResourceMapper;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.enums.MenuStatus;
import com.ghost.frame.modules.menu.mapper.MenuApiMapper;
import com.ghost.frame.modules.menu.mapper.MenuMapper;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.entity.PermissionRoleMenu;
import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMenuMapper;
import com.ghost.frame.modules.user.entity.User;
import com.ghost.frame.modules.user.entity.UserPermissionRole;
import com.ghost.frame.modules.user.enums.UserErrorCode;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import com.ghost.frame.modules.user.mapper.UserMapper;
import com.ghost.frame.modules.user.mapper.UserPermissionRoleMapper;
import com.ghost.frame.security.enums.PermissionErrorCode;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 接口权限判定单测，mock Mapper，不连库。
 */
@ExtendWith(MockitoExtension.class)
class ApiPermissionServiceTest {

  @Mock
  private UserMapper userMapper;

  @Mock
  private UserPermissionRoleMapper userPermissionRoleMapper;

  @Mock
  private PermissionRoleMapper permissionRoleMapper;

  @Mock
  private PermissionRoleMenuMapper permissionRoleMenuMapper;

  @Mock
  private MenuMapper menuMapper;

  @Mock
  private MenuApiMapper menuApiMapper;

  @Mock
  private ApiResourceMapper apiResourceMapper;

  @Mock
  private ApiResourceMatcher apiResourceMatcher;

  @InjectMocks
  private ApiPermissionService apiPermissionService;

  /**
   * 用户不存在时按未登录处理。
   */
  @Test
  void missingUserUnauthorized() {
    when(userMapper.selectOne(any())).thenReturn(null);
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNotNull(result);
    assertEquals(ErrorCode.UNAUTHORIZED.getCode(), result.getCode());
  }

  /**
   * 账号禁用返回 403。
   */
  @Test
  void lockedUserDisabled() {
    when(userMapper.selectOne(any())).thenReturn(user(UserRole.USER, UserStatus.LOCKED));
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNotNull(result);
    assertEquals(UserErrorCode.USER_DISABLED.getCode(), result.getCode());
    assertEquals(UserErrorCode.USER_DISABLED.getMessage(), result.getMessage());
  }

  /**
   * 超级管理员跳过资源匹配和菜单授权。
   */
  @Test
  void superAdminSkipGrant() {
    when(userMapper.selectOne(any())).thenReturn(
        user(UserRole.SUPER_ADMIN, UserStatus.NORMAL)
    );
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNull(result);
    verify(apiResourceMapper, never()).selectList(any());
  }

  /**
   * 未匹配到资源时业务码 404，提示仍是接口不可用。
   */
  @Test
  void unmatchedResource() {
    when(userMapper.selectOne(any())).thenReturn(user(UserRole.USER, UserStatus.NORMAL));
    when(apiResourceMapper.selectList(any())).thenReturn(List.of());
    when(apiResourceMatcher.match(any(), any(), any())).thenReturn(null);
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/unknown"
    );
    assertNotNull(result);
    assertEquals(PermissionErrorCode.API_UNAVAILABLE_UNMATCHED.getCode(), result.getCode());
    assertEquals("接口不可用", result.getMessage());
  }

  /**
   * 资源已移除时业务码 410，提示与未匹配相同。
   */
  @Test
  void removedResource() {
    when(userMapper.selectOne(any())).thenReturn(user(UserRole.USER, UserStatus.NORMAL));
    ApiResource removed = resource(9L, ApiResourceStatus.REMOVED);
    when(apiResourceMapper.selectList(any())).thenReturn(List.of(removed));
    when(apiResourceMatcher.match(any(), any(), any())).thenReturn(removed);
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNotNull(result);
    assertEquals(PermissionErrorCode.API_UNAVAILABLE_REMOVED.getCode(), result.getCode());
    assertEquals("接口不可用", result.getMessage());
  }

  /**
   * 资源存在但用户没有授权时返回 403。
   */
  @Test
  void existsWithoutGrant() {
    when(userMapper.selectOne(any())).thenReturn(user(UserRole.USER, UserStatus.NORMAL));
    ApiResource exists = resource(9L, ApiResourceStatus.EXISTS);
    when(apiResourceMapper.selectList(any())).thenReturn(List.of(exists));
    when(apiResourceMatcher.match(any(), any(), any())).thenReturn(exists);
    when(userPermissionRoleMapper.selectList(any())).thenReturn(List.of());
    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNotNull(result);
    assertEquals(PermissionErrorCode.FORBIDDEN.getCode(), result.getCode());
    assertEquals("没有访问该接口的权限", result.getMessage());
  }

  /**
   * 启用角色和启用菜单绑了该接口时放行。
   */
  @Test
  void grantWhenMenuBound() {
    when(userMapper.selectOne(any())).thenReturn(user(UserRole.ADMIN, UserStatus.NORMAL));
    ApiResource exists = resource(9L, ApiResourceStatus.EXISTS);
    when(apiResourceMapper.selectList(any())).thenReturn(List.of(exists));
    when(apiResourceMatcher.match(any(), any(), any())).thenReturn(exists);

    UserPermissionRole userRole = new UserPermissionRole();
    userRole.setPermissionRoleId(3L);
    when(userPermissionRoleMapper.selectList(any())).thenReturn(List.of(userRole));

    PermissionRole role = new PermissionRole();
    role.setId(3L);
    role.setStatus(PermissionRoleStatus.ENABLED);
    role.setDeleted(DeleteFlag.NOT_DELETED);
    when(permissionRoleMapper.selectList(any())).thenReturn(List.of(role));

    PermissionRoleMenu roleMenu = new PermissionRoleMenu();
    roleMenu.setMenuId(5L);
    when(permissionRoleMenuMapper.selectList(any())).thenReturn(List.of(roleMenu));

    Menu menu = new Menu();
    menu.setId(5L);
    menu.setStatus(MenuStatus.ENABLED);
    when(menuMapper.selectList(any())).thenReturn(List.of(menu));
    when(menuApiMapper.selectCount(any())).thenReturn(1L);

    BaseErrorCode result = apiPermissionService.check(
        1L, "GET", "/ghost/user/page"
    );
    assertNull(result);
  }

  private User user(UserRole role, UserStatus status) {
    User user = new User();
    user.setId(1L);
    user.setRole(role);
    user.setStatus(status);
    user.setDeleted(DeleteFlag.NOT_DELETED);
    return user;
  }

  private ApiResource resource(Long resourceId, ApiResourceStatus status) {
    ApiResource resource = new ApiResource();
    resource.setId(resourceId);
    resource.setPath("/ghost/user/page");
    resource.setMethod("GET");
    resource.setStatus(status);
    return resource;
  }
}
