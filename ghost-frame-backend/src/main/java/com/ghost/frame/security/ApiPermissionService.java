package com.ghost.frame.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ghost.frame.common.throwable.enums.BaseErrorCode;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.modules.api.entity.ApiResource;
import com.ghost.frame.modules.api.enums.ApiResourceStatus;
import com.ghost.frame.modules.api.mapper.ApiResourceMapper;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.menu.entity.Menu;
import com.ghost.frame.modules.menu.entity.MenuApi;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 接口权限判定。每次请求现查库，改完角色、菜单或绑定后下一次请求即可生效。
 *
 * @author 34592
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApiPermissionService {

  private final UserMapper userMapper;

  private final UserPermissionRoleMapper userPermissionRoleMapper;

  private final PermissionRoleMapper permissionRoleMapper;

  private final PermissionRoleMenuMapper permissionRoleMenuMapper;

  private final MenuMapper menuMapper;

  private final MenuApiMapper menuApiMapper;

  private final ApiResourceMapper apiResourceMapper;

  private final ApiResourceMatcher apiResourceMatcher;

  /**
   * 判断当前用户能否访问该请求。
   * 通过返回 null，拒绝返回对应错误码。
   *
   * @param userId 当前登录用户
   * @param requestMethod 请求方法
   * @param requestPath 请求路径
   * @return 拒绝时的错误码，通过时为 null
   */
  public BaseErrorCode check(
      Long userId,
      String requestMethod,
      String requestPath
  ) {
    User user = loadActiveUser(userId);
    // token 还在，但用户已删或不存在，按未登录处理，避免把失效账号当成无权限
    if (user == null) {
      log.warn("权限校验失败，用户不存在或已删除 userId={}", userId);
      return ErrorCode.UNAUTHORIZED;
    }
    if (UserStatus.LOCKED.equals(user.getStatus())) {
      log.warn("权限校验失败，账号已禁用 userId={}", userId);
      return UserErrorCode.USER_DISABLED;
    }
    // 超级管理员只要求登录且账号可用，不再匹配资源和菜单授权
    if (UserRole.SUPER_ADMIN.equals(user.getRole())) {
      return null;
    }
    return checkResourceGrant(userId, requestMethod, requestPath);
  }

  /**
   * 查出未删除的当前用户。
   *
   * @param userId 用户 ID
   * @return 用户，不存在或已删除时为 null
   */
  private User loadActiveUser(Long userId) {
    return userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getId, userId)
            .eq(User::getDeleted, DeleteFlag.NOT_DELETED)
    );
  }

  /**
   * 先匹配接口资源，再判断当前用户有没有授权。
   *
   * @param userId 当前用户
   * @param requestMethod 请求方法
   * @param requestPath 请求路径
   * @return 拒绝时的错误码，通过时为 null
   */
  private BaseErrorCode checkResourceGrant(
      Long userId,
      String requestMethod,
      String requestPath
  ) {
    // 匹配范围包含 REMOVED，才能把“没入库”和“已移除”分开
    List<ApiResource> resourceList = apiResourceMapper.selectList(
        new LambdaQueryWrapper<ApiResource>()
            .eq(ApiResource::getDeleted, DeleteFlag.NOT_DELETED)
    );
    ApiResource matched = apiResourceMatcher.match(
        resourceList, requestMethod, requestPath
    );
    if (matched == null) {
      log.warn(
          "未匹配到接口资源 method={} path={} userId={}",
          requestMethod,
          requestPath,
          userId
      );
      return PermissionErrorCode.API_UNAVAILABLE_UNMATCHED;
    }
    if (ApiResourceStatus.REMOVED.equals(matched.getStatus())) {
      log.warn(
          "接口资源已移除 id={} method={} path={} userId={}",
          matched.getId(),
          requestMethod,
          requestPath,
          userId
      );
      return PermissionErrorCode.API_UNAVAILABLE_REMOVED;
    }
    if (!hasApiGrant(userId, matched.getId())) {
      log.warn(
          "用户没有接口授权 userId={} apiResourceId={} method={} path={}",
          userId,
          matched.getId(),
          requestMethod,
          requestPath
      );
      return PermissionErrorCode.FORBIDDEN;
    }
    return null;
  }

  /**
   * 按用户 → 启用角色 → 启用菜单 → 菜单绑定接口判断授权。
   * 目录、页面、按钮都可以绑接口，不要求必须是按钮。
   *
   * @param userId 当前用户
   * @param apiResourceId 已匹配且仍存在的接口资源
   * @return 有授权返回 true
   */
  private boolean hasApiGrant(Long userId, Long apiResourceId) {
    List<Long> roleIdList = listEnabledRoleIds(userId);
    if (roleIdList.isEmpty()) {
      return false;
    }
    List<Long> menuIdList = listEnabledMenuIds(roleIdList);
    if (menuIdList.isEmpty()) {
      return false;
    }
    Long bindCount = menuApiMapper.selectCount(
        new LambdaQueryWrapper<MenuApi>()
            .in(MenuApi::getMenuId, menuIdList)
            .eq(MenuApi::getApiResourceId, apiResourceId)
            .eq(MenuApi::getDeleted, DeleteFlag.NOT_DELETED)
    );
    return bindCount != null && bindCount > 0;
  }

  /**
   * 查出用户当前仍启用的权限角色。
   *
   * @param userId 当前用户
   * @return 启用角色 ID 列表
   */
  private List<Long> listEnabledRoleIds(Long userId) {
    List<UserPermissionRole> bindList = userPermissionRoleMapper.selectList(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getUserId, userId)
            .eq(UserPermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
    );
    if (bindList.isEmpty()) {
      return List.of();
    }
    List<Long> roleIdList = bindList.stream()
        .map(UserPermissionRole::getPermissionRoleId)
        .distinct()
        .toList();
    List<PermissionRole> roleList = permissionRoleMapper.selectList(
        new LambdaQueryWrapper<PermissionRole>()
            .in(PermissionRole::getId, roleIdList)
            .eq(PermissionRole::getStatus, PermissionRoleStatus.ENABLED)
            .eq(PermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
    );
    return roleList.stream().map(PermissionRole::getId).toList();
  }

  /**
   * 查出这些角色当前仍启用的菜单。
   *
   * @param roleIdList 启用角色
   * @return 启用菜单 ID 列表
   */
  private List<Long> listEnabledMenuIds(List<Long> roleIdList) {
    List<PermissionRoleMenu> bindList = permissionRoleMenuMapper.selectList(
        new LambdaQueryWrapper<PermissionRoleMenu>()
            .in(PermissionRoleMenu::getPermissionRoleId, roleIdList)
            .eq(PermissionRoleMenu::getDeleted, DeleteFlag.NOT_DELETED)
    );
    if (bindList.isEmpty()) {
      return List.of();
    }
    List<Long> menuIdList = bindList.stream()
        .map(PermissionRoleMenu::getMenuId)
        .distinct()
        .toList();
    List<Menu> menuList = menuMapper.selectList(
        new LambdaQueryWrapper<Menu>()
            .in(Menu::getId, menuIdList)
            .eq(Menu::getStatus, MenuStatus.ENABLED)
            .eq(Menu::getDeleted, DeleteFlag.NOT_DELETED)
    );
    return menuList.stream().map(Menu::getId).toList();
  }
}
