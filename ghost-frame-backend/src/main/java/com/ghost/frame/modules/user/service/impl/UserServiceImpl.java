package com.ghost.frame.modules.user.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ghost.frame.common.throwable.enums.ErrorCode;
import com.ghost.frame.common.throwable.exception.BusinessException;
import com.ghost.frame.modules.common.entity.PageResult;
import com.ghost.frame.modules.user.dto.*;
import com.ghost.frame.modules.user.entity.User;
import com.ghost.frame.modules.common.enums.DeleteFlag;
import com.ghost.frame.modules.user.entity.UserPermissionRole;
import com.ghost.frame.modules.user.enums.UserErrorCode;
import com.ghost.frame.modules.user.enums.UserRole;
import com.ghost.frame.modules.user.enums.UserStatus;
import com.ghost.frame.modules.user.mapper.UserPermissionRoleMapper;
import com.ghost.frame.modules.user.service.UserService;
import com.ghost.frame.modules.user.mapper.UserMapper;
import com.ghost.frame.modules.menu.service.MenuService;
import com.ghost.frame.modules.permission.entity.PermissionRole;
import com.ghost.frame.modules.permission.enums.PermissionRoleStatus;
import com.ghost.frame.modules.permission.mapper.PermissionRoleMapper;
import com.ghost.frame.modules.user.vo.CurrentUserRoleVO;
import com.ghost.frame.modules.user.vo.CurrentUserVO;
import com.ghost.frame.modules.user.vo.LoginRequestVO;
import com.ghost.frame.modules.user.vo.UserPageVO;
import com.ghost.frame.modules.user.vo.UserVO;
import com.ghost.frame.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
* @author 34592
* @description 针对表【user(用户表)】的数据库操作Service实现
* @createDate 2026-08-09 11:07:24
*/
@Service
@Slf4j
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService{

  private final UserMapper userMapper;

  private final PasswordEncoder passwordEncoder;

  private final JwtUtil jwtUtil;
  
  private final UserPermissionRoleMapper userPermissionRoleMapper;

  private final MenuService menuService;

  private final PermissionRoleMapper permissionRoleMapper;
  

  /**
   * 登录
   * @param loginRequestDTO 登录参数
   * @return 登录结果
   */
  @Override
  public LoginRequestVO login(LoginRequestDTO loginRequestDTO) {
    User user = userMapper.selectOne(
        new LambdaQueryWrapper<User>()
            .eq(User::getUsername, loginRequestDTO.getUsername())
            .eq(User::getDeleted, DeleteFlag.NOT_DELETED)
    );
    
    if (ObjectUtil.isAllEmpty(user) || !passwordEncoder.matches(loginRequestDTO.getPassword(), user.getPassword())){
      log.warn(
          "登录失败，用户名：{}，失败原因：{}",
          loginRequestDTO.getUsername(),
          UserErrorCode.USERNAME_OR_PASSWORD_ERROR.getMessage()
      );
      throw new BusinessException(UserErrorCode.USERNAME_OR_PASSWORD_ERROR);
    }
    if (user.getStatus().equals(UserStatus.LOCKED)){
      log.warn(
          "登录失败，用户名：{}，失败原因：{}",
          loginRequestDTO.getUsername(),
          UserErrorCode.USER_DISABLED.getMessage()
      );
      throw new BusinessException(UserErrorCode.USER_DISABLED);
    }
    log.info("登录成功，用户名：{}，用户id：{}", user.getUsername(), user.getId());
    return new LoginRequestVO(
        user.getId(), 
        user.getNickname(), 
        user.getUsername(), 
        user.getRole(), 
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
    );
  }

  /**
   * 注册
   * @param registerRequestDTO 注册参数
   * @return 注册结果
   */
  @Override
  public LoginRequestVO register(RegisterRequestDTO registerRequestDTO) {
    User userOne = userMapper.selectOne(
        new LambdaQueryWrapper<User>().eq(User::getUsername, registerRequestDTO.getUsername())
    );

    User user = new User();

    Long l = userMapper.selectCount(
        new LambdaQueryWrapper<User>().eq(User::getNickname, registerRequestDTO.getNickname())
    );

    if (l > 0){
      throw new BusinessException(UserErrorCode.NICKNAME_EXISTS);
    }

    if (ObjectUtil.isNotEmpty(userOne)){
      if (userOne.getDeleted().equals(DeleteFlag.NOT_DELETED)){
        throw new BusinessException(UserErrorCode.USERNAME_EXISTS);
      }
      
      user.setId(userOne.getId());
      user.setNickname(registerRequestDTO.getNickname());
      user.setUsername(registerRequestDTO.getUsername());
      user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
      user.setRole(UserRole.USER);
      user.setStatus(UserStatus.NORMAL);
      user.setDeleted(DeleteFlag.NOT_DELETED);
      
      userMapper.update(
          user, new LambdaQueryWrapper<User>().eq(User::getId, userOne.getId())
      );

      return new LoginRequestVO(
          user.getId(),
          user.getNickname(),
          user.getUsername(),
          user.getRole(),
          jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
          jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
      );
    }
    
    user.setNickname(registerRequestDTO.getNickname());
    user.setUsername(registerRequestDTO.getUsername());
    user.setPassword(passwordEncoder.encode(registerRequestDTO.getPassword()));
    user.setRole(UserRole.USER);
    user.setStatus(UserStatus.NORMAL);
    user.setDeleted(DeleteFlag.NOT_DELETED);
    
    userMapper.insert(user);

    return new LoginRequestVO(
        user.getId(),
        user.getNickname(),
        user.getUsername(),
        user.getRole(),
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        jwtUtil.generateRefreshToken(user.getId(), user.getUsername())
    );
  }

  /**
   * 获取当前用户信息
   * @param userId 用户ID
   * @return 用户信息
   */
  @Override
  public CurrentUserVO obtainTheCurrentUser(Long userId) {
    LoginRequestVO storedUser = userMapper.getUserInformation(userId);
    if (ObjectUtil.isEmpty(storedUser)) {
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }
    CurrentUserVO currentUserVO = new CurrentUserVO();
    currentUserVO.setId(storedUser.getId());
    currentUserVO.setNickname(storedUser.getNickname());
    currentUserVO.setUsername(storedUser.getUsername());
    currentUserVO.setRole(storedUser.getRole());
    currentUserVO.setRoleList(listEnabledRoles(userId));
    currentUserVO.setMenuList(
        menuService.listVisibleMenus(userId, storedUser.getRole())
    );
    return currentUserVO;
  }

  /**
   * 查出当前用户已绑定且启用的权限角色。
   *
   * @param userId 当前用户
   * @return 权限角色列表，没有时为空列表
   */
  private List<CurrentUserRoleVO> listEnabledRoles(Long userId) {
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
    List<CurrentUserRoleVO> roleVOList = new ArrayList<>();
    for (PermissionRole role : roleList) {
      CurrentUserRoleVO roleVO = new CurrentUserRoleVO();
      roleVO.setRoleId(role.getId());
      roleVO.setRoleCode(role.getCode());
      roleVO.setRoleName(role.getName());
      roleVOList.add(roleVO);
    }
    return roleVOList;
  }

  /**
   * 刷新token
   * @param refreshRequestDTO 刷新token参数
   * @return 刷新结果
   */
  @Override
  public LoginRequestVO refresh(RefreshRequestDTO refreshRequestDTO) {
    if (!jwtUtil.isRefreshToken(refreshRequestDTO.getRefreshToken())){
      throw new BusinessException(ErrorCode.UNAUTHORIZED);
    }
    Long userId = jwtUtil.getUserId(refreshRequestDTO.getRefreshToken());
    User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
        .eq(User::getId, userId)
        .eq(User::getDeleted, DeleteFlag.NOT_DELETED)
    );
    if (ObjectUtil.isEmpty(user)){
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }
    if (user.getStatus().equals(UserStatus.LOCKED)){
      throw new BusinessException(UserErrorCode.USER_DISABLED);
    }
    return new LoginRequestVO(
        user.getId(),
        user.getNickname(),
        user.getUsername(),
        user.getRole(),
        jwtUtil.generateAccessToken(user.getId(), user.getUsername()),
        refreshRequestDTO.getRefreshToken()
    );
  }

  /**
   * 用户信息分页查询
   * @param dto 分页查询参数
   * @return 分页查询结果
   */
  @Override
  public PageResult<UserPageVO> pageUsers(UserPageDTO dto) {
    Page<UserPageVO> userPageVOPage = new Page<>(dto.getPageNum(), dto.getPageSize());
    Page<UserPageVO> userVOPage = userMapper.selectUserPage(userPageVOPage, dto);
    return PageResult.of(userVOPage);
  }

  /**
   * 根据用户ID获取用户信息
   * @param userId 用户ID
   * @return 用户信息
   */
  @Override
  public UserVO getByUserId(Long userId) {
    User user = userMapper.selectById(userId);
    if (ObjectUtil.isEmpty(user)) {
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }
    if (user.getDeleted().equals(DeleteFlag.DELETED)) {
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }

    UserVO userVO = UserVO.toUserVO(user);
    List<UserPermissionRole> roleRows = userPermissionRoleMapper.selectList(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getUserId, userId)
            .eq(UserPermissionRole::getDeleted, DeleteFlag.NOT_DELETED)
    );
    List<UserBindRoleDTO> bindRoleDTOList = new ArrayList<>();
    for (UserPermissionRole roleRow : roleRows) {
      UserBindRoleDTO bindRoleDTO = new UserBindRoleDTO();
      bindRoleDTO.setRoleId(roleRow.getPermissionRoleId());
      bindRoleDTO.setRoleCode(roleRow.getRoleCode());
      bindRoleDTO.setRoleName(roleRow.getRoleName());
      bindRoleDTOList.add(bindRoleDTO);
    }
    userVO.setUserBindRoleDTOList(bindRoleDTOList);
    return userVO;
  }

  /**
   * 新增用户
   * @param newUserDTO 新增用户参数
   * @return 新增结果
   */
  @Override
  @Transactional
  public String addUser(NewUserDTO newUserDTO) {
    if (ObjectUtil.isEmpty(newUserDTO)){
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }
    User storedUser = userMapper.selectOne(
        new LambdaQueryWrapper<User>().eq(User::getUsername, newUserDTO.getUsername())
    );
    if (ObjectUtil.isNotEmpty(storedUser)
        && DeleteFlag.NOT_DELETED.equals(storedUser.getDeleted())) {
      throw new BusinessException(UserErrorCode.USERNAME_EXISTS);
    }

    User user = new User();
    user.setNickname(newUserDTO.getNickName());
    user.setUsername(newUserDTO.getUsername());
    user.setPassword(passwordEncoder.encode("123456"));
    user.setRole(newUserDTO.getRole());
    user.setStatus(newUserDTO.getStatus());
    user.setRemark(newUserDTO.getRemark());
    user.setDeleted(DeleteFlag.NOT_DELETED);

    if (ObjectUtil.isNotEmpty(storedUser)) {
      user.setId(storedUser.getId());
      userMapper.update(
          user,
          new LambdaUpdateWrapper<User>().eq(User::getId, storedUser.getId())
      );
      userPermissionRoleMapper.delete(
          new LambdaQueryWrapper<UserPermissionRole>()
              .eq(UserPermissionRole::getUserId, storedUser.getId())
      );
    } else {
      userMapper.insert(user);
    }

    insertUserRoles(user, newUserDTO.getUserBindRoleDTOList());

    return "新增成功";
  }

  /**
   * 更新用户
   * @param newUserDTO 更新用户参数
   * @return 更新结果
   */
  @Override
  @Transactional
  public String updateUser(NewUserDTO newUserDTO) {
    if (ObjectUtil.isEmpty(newUserDTO)){
      throw new BusinessException(ErrorCode.PARAM_ERROR);
    }

    Long count = this.lambdaQuery()
        .eq(User::getUsername, newUserDTO.getUsername())
        .ne(User::getId, newUserDTO.getId())
        .count();
    if (count > 0){
      throw new BusinessException(UserErrorCode.USERNAME_EXISTS);
    }
    
    User user = userMapper.selectById(newUserDTO.getId());
    if (ObjectUtil.isEmpty(user) || DeleteFlag.DELETED.equals(user.getDeleted())) {
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }

    User patch = new User();
    patch.setId(newUserDTO.getId());
    patch.setNickname(newUserDTO.getNickName());
    patch.setUsername(newUserDTO.getUsername());
    patch.setRole(newUserDTO.getRole());
    patch.setStatus(newUserDTO.getStatus());
    patch.setRemark(newUserDTO.getRemark());
    this.updateById(patch);
    
    syncUserRole(newUserDTO);
    
    return "更新成功";
  }

  /**
   * 删除用户。逻辑删除用户，并物理删除其角色关联。
   *
   * @param userId 用户 ID
   * @return 删除结果
   */
  @Override
  @Transactional
  public String deleteUser(Long userId) {
    User user = userMapper.selectById(userId);
    if (ObjectUtil.isEmpty(user) || DeleteFlag.DELETED.equals(user.getDeleted())) {
      throw new BusinessException(UserErrorCode.USER_NOT_FOUND);
    }
    userMapper.update(
        null,
        new LambdaUpdateWrapper<User>()
            .eq(User::getId, userId)
            .set(User::getDeleted, DeleteFlag.DELETED)
    );
    userPermissionRoleMapper.delete(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getUserId, userId)
    );
    return "删除成功";
  }

  /**
   * 写入用户角色关联。列表为空时不写。
   *
   * @param user 用户
   * @param bindRoleDTOList 角色列表
   */
  private void insertUserRoles(User user, List<UserBindRoleDTO> bindRoleDTOList) {
    if (ObjectUtil.isEmpty(bindRoleDTOList)) {
      return;
    }
    List<UserPermissionRole> list = bindRoleDTOList.stream()
        .map(userBindRoleDTO -> new UserPermissionRole(
            null,
            user.getId(),
            user.getUsername(),
            userBindRoleDTO.getRoleId(),
            userBindRoleDTO.getRoleCode(),
            userBindRoleDTO.getRoleName()
        )).toList();
    userPermissionRoleMapper.insert(list);
  }

  /**
   * 同步用户角色
   * @param newUserDTO 用户参数
   */
  private void syncUserRole(NewUserDTO newUserDTO) {

    List<UserPermissionRole> userPermissionRoles = userPermissionRoleMapper.selectList(
        new LambdaQueryWrapper<UserPermissionRole>()
            .eq(UserPermissionRole::getUserId, newUserDTO.getId())
    );

    List<UserBindRoleDTO> userBindRoleDTOList = newUserDTO.getUserBindRoleDTOList();
    if (userBindRoleDTOList == null) {
      userBindRoleDTOList = List.of();
    }
    Map<Long, UserBindRoleDTO> incomingByRoleId = new HashMap<>();
    for (UserBindRoleDTO userBindRoleDTO : userBindRoleDTOList) {
      incomingByRoleId.put(userBindRoleDTO.getRoleId(), userBindRoleDTO);
    }

    // 需要删除的用户角色ID
    ArrayList<Long> removeIds = new ArrayList<>();
    // 库中已有的用户角色ID
    HashSet<Long> storedRoleIds = new HashSet<>();
    for (UserPermissionRole userPermissionRole : userPermissionRoles) {
      storedRoleIds.add(userPermissionRole.getPermissionRoleId());
      if (!incomingByRoleId.containsKey(userPermissionRole.getPermissionRoleId())){
        removeIds.add(userPermissionRole.getId());
      }
    }
    if (ObjectUtil.isNotEmpty(removeIds)){
      userPermissionRoleMapper.deleteByIds(removeIds);
    }

    if (ObjectUtil.isNotEmpty(userPermissionRoles)
        && !userPermissionRoles.get(0).getUsername().equals(newUserDTO.getUsername())) {
      userPermissionRoleMapper.updateByIdUsernames(newUserDTO.getId(), newUserDTO.getUsername());
    }

    List<UserPermissionRole> insertList = new ArrayList<>();
    for (UserBindRoleDTO value : incomingByRoleId.values()) {
      if (storedRoleIds.contains(value.getRoleId())){
        continue;
      }
      insertList.add(new UserPermissionRole(
          null,
          newUserDTO.getId(),
          newUserDTO.getUsername(),
          value.getRoleId(),
          value.getRoleCode(),
          value.getRoleName()
      ));
    }
    if (ObjectUtil.isNotEmpty(insertList)){
      userPermissionRoleMapper.insert(insertList);
    }
  }
}




